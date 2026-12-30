package org.mage.test.combat;

import mage.abilities.Ability;
import mage.abilities.common.SimpleStaticAbility;
import mage.abilities.effects.common.combat.AttacksIfAbleAllEffect;
import mage.abilities.costs.mana.ManaCostsImpl;
import mage.abilities.effects.common.combat.BlocksIfAbleAllEffect;
import mage.abilities.effects.common.combat.CantBeBlockedByMoreThanOneAllEffect;
import mage.abilities.effects.common.combat.CantBlockUnlessPayManaAllEffect;
import mage.abilities.effects.common.continuous.GainAbilityAllEffect;
import mage.abilities.keyword.MenaceAbility;
import mage.constants.Duration;
import mage.constants.PhaseStep;
import mage.constants.RangeOfInfluence;
import mage.constants.Zone;
import mage.filter.StaticFilters;
import mage.filter.common.FilterCreaturePermanent;
import mage.filter.predicate.mageobject.NamePredicate;
import mage.game.Game;
import mage.game.permanent.Permanent;
import mage.util.ThreadUtils;
import org.junit.Assert;
import org.junit.Test;
import org.mage.test.player.TestComputerPlayer;
import org.mage.test.player.TestPlayer;
import org.mage.test.serverside.base.CardTestPlayerBase;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * CR 509.1c: a declaration of blockers is illegal only if it obeys fewer requirements than the
 * maximum that could be obeyed without disobeying a restriction. With an attacker that has menace
 * and must be blocked if able, a second one that must be blocked if able and only two possible
 * blockers, one obeyed requirement is that maximum, so several declarations are legal.
 * <p>
 * The defender here is a "human" seat: the engine tells it that a declaration is illegal and asks
 * again without a limit, it repairs nothing on its own.
 */
public class MustBeBlockedAndMenaceTest extends CardTestPlayerBase {

    private static final String MENACE = "Canopy Stalker"; // must be blocked if able, gets menace
    private static final String PLAIN = "Gaea's Protector"; // must be blocked if able
    private static final String X = "Silvercoat Lion";
    private static final String Y = "Grizzly Bears";
    private static final String Z = "Hill Giant";

    @Override
    protected TestPlayer createNewPlayer(String playerName, RangeOfInfluence rangeOfInfluence) {
        return new DeclaringPlayer(new TestComputerPlayer(playerName, rangeOfInfluence));
    }

    /**
     * Offer the declarations one after another and return how many of them the engine asked for;
     * the last one that was asked for is the one it accepted.
     */
    private int declare(List<String> blockers, List<String> attackers, String[]... declarations) {
        FilterCreaturePermanent filter = new FilterCreaturePermanent();
        filter.add(new NamePredicate(MENACE));
        Ability menace = new SimpleStaticAbility(
                new GainAbilityAllEffect(new MenaceAbility(), Duration.WhileOnBattlefield, filter));
        addCustomCardWithAbility("menace for the stalker", playerA, menace);
        for (String attacker : attackers) {
            addCard(Zone.BATTLEFIELD, playerA, attacker);
            attack(1, playerA, attacker, playerB);
        }
        for (String blocker : blockers) {
            addCard(Zone.BATTLEFIELD, playerB, blocker);
        }
        DeclaringPlayer defender = (DeclaringPlayer) playerB;
        defender.declarations.addAll(Arrays.asList(declarations));
        setStopAt(1, PhaseStep.DECLARE_BLOCKERS);
        execute();
        return defender.asked[0];
    }

    private static final String[] NONE = {};

    private void assertAccepted(String[]... declaration) {
        Assert.assertEquals("the declaration is legal and must be accepted at once", 1,
                declare(Arrays.asList(X, Y), Arrays.asList(MENACE, PLAIN), declaration));
    }

    private void assertRefusedFirst(int refused, List<String> blockers, String[]... declarations) {
        Assert.assertEquals("refused declarations", refused,
                declare(blockers, Arrays.asList(MENACE, PLAIN), declarations) - 1);
    }

    @Test
    public void test_OneBlocksThePlainOne_TheOtherIsIdle() {
        assertAccepted(new String[]{X, PLAIN});
        assertBlocking(X, 1);
        assertBlocking(Y, 0);
    }

    @Test
    public void test_BothBlockTheMenaceOne() {
        assertAccepted(new String[]{X, MENACE, Y, MENACE});
        assertBlocking(X, 1);
        assertBlocking(Y, 1);
    }

    @Test
    public void test_BothBlockThePlainOne() {
        assertAccepted(new String[]{X, PLAIN, Y, PLAIN});
        assertBlocking(X, 1);
        assertBlocking(Y, 1);
    }

    /** No block obeys no requirement, one on each obeys the plain one but breaks menace. */
    @Test
    public void test_NoBlockIsStillRefused() {
        assertRefusedFirst(2, Arrays.asList(X, Y),
                NONE,
                new String[]{X, MENACE, Y, PLAIN},
                new String[]{X, PLAIN}
        );
    }

    /** With three possible blockers both requirements can be obeyed, so both have to be. */
    @Test
    public void test_ThreeBlockersHaveToObeyBoth() {
        assertRefusedFirst(4, Arrays.asList(X, Y, Z),
                NONE,
                new String[]{X, PLAIN},
                new String[]{X, MENACE, Y, MENACE},
                new String[]{X, MENACE, Y, MENACE, Z, MENACE},
                new String[]{X, MENACE, Y, MENACE, Z, PLAIN}
        );
    }

    /** Two plain ones obey two requirements, the menace one alone would obey only one. */
    @Test
    public void test_TwoPlainOnesCountMoreThanTheMenaceOne() {
        Assert.assertEquals("refused declarations", 1, declare(
                Arrays.asList(X, Y), Arrays.asList(MENACE, PLAIN, "Vinebred Brawler"),
                new String[]{X, MENACE, Y, MENACE},
                new String[]{X, PLAIN, Y, "Vinebred Brawler"}
        ) - 1);
    }

    /** The blocker that is bound can be replaced by the idle one, so both requirements can be obeyed. */
    @Test
    public void test_BoundBlockerIsReplaceable() {
        // only the reach creature can block the flyer
        addCustomFlying();
        Assert.assertEquals("refused declarations", 1, declare(
                Arrays.asList("Giant Spider", Y), Arrays.asList(PLAIN, "Vinebred Brawler"),
                new String[]{"Giant Spider", PLAIN},
                new String[]{"Giant Spider", "Vinebred Brawler", Y, PLAIN}
        ) - 1);
    }

    private void addCustomFlying() {
        FilterCreaturePermanent filter = new FilterCreaturePermanent();
        filter.add(new NamePredicate("Vinebred Brawler"));
        addCustomCardWithAbility("flying for the brawler", playerA, new SimpleStaticAbility(
                new GainAbilityAllEffect(mage.abilities.keyword.FlyingAbility.getInstance(), Duration.WhileOnBattlefield, filter)));
    }

    /** CR 509.1b before 509.1c: only one creature may block, so the menace one can't be blocked at all. */
    @Test
    public void test_SilentArbiterMakesTheMenaceRequirementImpossible() {
        addCard(Zone.BATTLEFIELD, playerA, "Silent Arbiter");
        Assert.assertEquals("no block is legal", 1,
                declare(Arrays.asList(X, Y), Arrays.asList(MENACE), new String[][]{NONE}));
    }

    /** The engine repairs the declaration of a computer player: it may not leave the menace one with a single blocker. */
    @Test
    public void test_ComputerDefenderBlocksTheMenaceOneWithTwo() {
        declare(Arrays.asList(X, Y), Arrays.asList(MENACE));
        assertBlocking(X, 1);
        assertBlocking(Y, 1);
    }

    /** CR 509.1b: Gorm must be blocked by two if able, the plain one by one; two creatures can't do both. */
    @Test
    public void test_MustBeBlockedByTwo() {
        Assert.assertEquals("one requirement is all that two creatures can obey", 1, declare(
                Arrays.asList(X, Y), Arrays.asList("Gorm the Great", PLAIN),
                new String[][]{{X, "Gorm the Great", Y, "Gorm the Great"}}));
    }

    private int declareAgainst(List<String> blockers, List<String> attackers, String[]... declarations) {
        return declare(blockers, attackers, declarations) - 1;
    }

    private void addCantBeBlockedByMoreThanOne() {
        addCustomCardWithAbility("max one", playerA, new SimpleStaticAbility(
                new CantBeBlockedByMoreThanOneAllEffect(StaticFilters.FILTER_PERMANENT_CREATURES)));
    }

    /** CR 509.1c: nobody has to pay a cost to obey a requirement. */
    @Test
    public void test_BlockThatCostsManaIsNotRequired() {
        Assert.assertEquals("no block is legal", 0, declareAgainst(
                Arrays.asList(X), Arrays.asList(PLAIN, "Archangel of Tithes"), new String[][]{NONE}));
    }

    /** Menace and "can't be blocked by more than one" leave no legal block. */
    @Test
    public void test_MaximumBelowMenaceMakesTheRequirementImpossible() {
        addCantBeBlockedByMoreThanOne();
        Assert.assertEquals("no block is legal", 0, declareAgainst(
                Arrays.asList(X, Y), Arrays.asList(MENACE), new String[][]{NONE}));
    }

    /** Gorm has two requirements: with at most one blocker "blocked if able" can still be obeyed. */
    @Test
    public void test_MaximumOfOneLimitsGormToOneBlocker() {
        addCantBeBlockedByMoreThanOne();
        Assert.assertEquals("refused declarations", 1, declareAgainst(
                Arrays.asList(X, Y), Arrays.asList("Gorm the Great"),
                NONE, new String[]{X, "Gorm the Great"}));
    }

    @Test
    public void test_CreatureThatCantBlockAloneIsNotRequiredAlone() {
        Assert.assertEquals("no block is legal", 0, declareAgainst(
                Arrays.asList("Mogg Flunkies"), Arrays.asList(PLAIN), new String[][]{NONE}));
    }

    /** The other creature can block the attacker instead of the one that can't block alone. */
    @Test
    public void test_AnotherCreatureTakesThePlaceOfTheOneThatCantBlockAlone() {
        Assert.assertEquals("refused declarations", 1, declareAgainst(
                Arrays.asList("Mogg Flunkies", X), Arrays.asList(PLAIN),
                NONE, new String[]{X, PLAIN}));
    }

    /** Together they obey both requirements, so both have to block. */
    @Test
    public void test_CreatureThatCantBlockAloneBlocksWithAnother() {
        Assert.assertEquals("refused declarations", 1, declareAgainst(
                Arrays.asList("Mogg Flunkies", X), Arrays.asList(PLAIN, "Vinebred Brawler"),
                new String[]{X, PLAIN},
                new String[]{X, PLAIN, "Mogg Flunkies", "Vinebred Brawler"}));
    }

    /**
     * Many attackers with the requirement: the search for the maximum stays quick. The timeout is
     * generous for a slow machine; a search over every combination of 30 blockers would not end.
     */
    @Test(timeout = 120_000)
    public void test_ManyRequirements() {
        // the timeout runs the test in its own thread, game code accepts only a game thread
        ThreadUtils.setGameThreadStatus(currentGame.getId(), "");
        addAllAttack();
        addCard(Zone.BATTLEFIELD, playerA, PLAIN, 30);
        addCard(Zone.BATTLEFIELD, playerA, MENACE, 10);
        addCard(Zone.BATTLEFIELD, playerB, X, 30);
        List<String> legal = new ArrayList<>();
        for (int i = 0; i < 30; i++) {
            legal.add(X + '#' + i);
            legal.add(PLAIN + '#' + i);
        }
        Assert.assertEquals("refused declarations", 1, declareAgainst(
                Arrays.asList(), Arrays.asList(), NONE, legal.toArray(new String[0])));
    }

    /** Only ten menace attackers are combined; a declaration that obeys more is still accepted. */
    @Test
    public void test_MoreThanTenMenaceAttackers() {
        addAllAttack();
        addCard(Zone.BATTLEFIELD, playerA, MENACE, 11);
        addCard(Zone.BATTLEFIELD, playerB, X, 22);
        List<String> legal = new ArrayList<>();
        for (int i = 0; i < 22; i++) {
            legal.add(X + '#' + i);
            legal.add(MENACE + '#' + (i / 2));
        }
        Assert.assertEquals("refused declarations", 1, declareAgainst(
                Arrays.asList(), Arrays.asList(), NONE, legal.toArray(new String[0])));
    }

    private void addAllAttack() {
        addCustomCardWithAbility("all attack", playerA, new SimpleStaticAbility(
                new AttacksIfAbleAllEffect(StaticFilters.FILTER_PERMANENT_CREATURES)));
    }

    private void addAllBlock() {
        addCustomCardWithAbility("all block", playerA, new SimpleStaticAbility(
                new BlocksIfAbleAllEffect(StaticFilters.FILTER_PERMANENT_CREATURES)));
    }

    /** CR 509.1c: "blocks each combat if able" does not make anyone pay a cost. */
    @Test
    public void test_BlockIfAbleDoesNotRequireAPaidBlock() {
        addAllBlock();
        Assert.assertEquals("no block is legal", 0, declareAgainst(
                Arrays.asList(X), Arrays.asList(Z, "Archangel of Tithes"), new String[][]{NONE}));
    }

    /** The second creature would have to pay, so the menace attacker can't get two blockers. */
    @Test
    public void test_BlockIfAbleDoesNotCountCreaturesThatWouldHaveToPay() {
        addAllBlock();
        FilterCreaturePermanent filter = new FilterCreaturePermanent();
        filter.add(new NamePredicate(Y));
        addCustomCardWithAbility("bears pay", playerA, new SimpleStaticAbility(
                new CantBlockUnlessPayManaAllEffect(new ManaCostsImpl<>("{1}"), false, filter)));
        Assert.assertEquals("no block is legal", 0, declareAgainst(
                Arrays.asList(X, Y), Arrays.asList(MENACE), new String[][]{NONE}));
    }

    @Test
    public void test_BlockIfAbleDoesNotRequireALoneCreatureThatCantBlockAlone() {
        addAllBlock();
        Assert.assertEquals("no block is legal", 0, declareAgainst(
                Arrays.asList("Mogg Flunkies"), Arrays.asList(Z), new String[][]{NONE}));
    }

    @Test
    public void test_BlockIfAbleRequiresTheCreatureThatCantBlockAloneWithAnother() {
        addAllBlock();
        Assert.assertEquals("refused declarations", 2, declareAgainst(
                Arrays.asList("Mogg Flunkies", X), Arrays.asList(Z),
                NONE, new String[]{X, Z}, new String[]{X, Z, "Mogg Flunkies", Z}));
    }

    @Test
    public void test_BlockIfAbleRequiresTwoThatCantBlockAlone() {
        addAllBlock();
        Assert.assertEquals("refused declarations", 1, declareAgainst(
                Arrays.asList("Mogg Flunkies", "Mogg Flunkies"), Arrays.asList(Z),
                NONE, new String[]{"Mogg Flunkies", Z, "Mogg Flunkies#1", Z}));
    }

    @Test
    public void test_BlockIfAbleComputerBlocksWithBoth() {
        addAllBlock();
        declare(Arrays.asList("Mogg Flunkies", X), Arrays.asList(Z));
        assertBlocking("Mogg Flunkies", 1);
        assertBlocking(X, 1);
    }

    /** It paid to block one attacker; blocking the second one too would cost again. */
    @Test
    public void test_BlockAllAttackersDoesNotRequireAPaidBlock() {
        addCard(Zone.BATTLEFIELD, playerB, "Plains", 2);
        addCard(Zone.HAND, playerB, "Blaze of Glory");
        addCustomCardWithAbility("blocks cost", playerA, new SimpleStaticAbility(
                new CantBlockUnlessPayManaAllEffect(new ManaCostsImpl<>("{1}"))));
        castSpell(1, PhaseStep.DECLARE_ATTACKERS, playerB, "Blaze of Glory", X);
        setChoice(playerB, true); // pay {1} to block
        Assert.assertEquals("one paid block is legal", 0, declareAgainst(
                Arrays.asList(X), Arrays.asList(Z, Y), new String[][]{{X, Z}}));
        assertBlocking(X, 1);
    }

    private void assertBlocking(String name, int amount) {
        Assert.assertEquals(name + " blocking", amount, getPermanent(name, playerB).getBlocking());
    }

    static final class DeclaringPlayer extends TestPlayer {

        // shared with the copies of the game state
        private final List<String[]> declarations;
        private final int[] asked;

        private DeclaringPlayer(TestComputerPlayer computerPlayer) {
            super(computerPlayer);
            this.declarations = new ArrayList<>();
            this.asked = new int[1];
        }

        private DeclaringPlayer(final DeclaringPlayer player) {
            super(player);
            this.declarations = player.declarations;
            this.asked = player.asked;
        }

        @Override
        public DeclaringPlayer copy() {
            return new DeclaringPlayer(this);
        }

        @Override
        public boolean isHuman() {
            // the engine takes another way for a seat that decides on its own
            return !declarations.isEmpty();
        }

        @Override
        public void selectBlockers(Ability source, Game game, UUID defendingPlayerId) {
            if (declarations.isEmpty()) {
                return;
            }
            Assert.assertTrue("the engine refused every declaration, the last one was "
                    + Arrays.toString(declarations.get(declarations.size() - 1)), asked[0] < declarations.size());
            for (Permanent permanent : game.getBattlefield().getAllActivePermanents(getId())) {
                game.getCombat().removeBlocker(permanent.getId(), game);
            }
            String[] declaration = declarations.get(asked[0]++);
            for (int i = 0; i < declaration.length; i += 2) {
                declareBlocker(defendingPlayerId, find(declaration[i], game), find(declaration[i + 1], game), game);
            }
        }

        /**
         * "Name#2" is the third permanent of that name.
         */
        private static UUID find(String description, Game game) {
            String[] parts = description.split("#");
            return game.getBattlefield().getAllActivePermanents().stream()
                    .filter(permanent -> permanent.getName().equals(parts[0]))
                    .skip(parts.length > 1 ? Integer.parseInt(parts[1]) : 0)
                    .findFirst()
                    .map(Permanent::getId)
                    .orElseThrow(() -> new AssertionError("no permanent " + description));
        }
    }
}
