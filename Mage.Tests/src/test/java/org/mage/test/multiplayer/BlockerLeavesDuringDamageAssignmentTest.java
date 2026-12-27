package org.mage.test.multiplayer;

import mage.abilities.common.SimpleStaticAbility;
import mage.abilities.effects.common.continuous.GainAbilityAllEffect;
import mage.abilities.keyword.TrampleAbility;
import mage.constants.Duration;
import mage.constants.MultiAmountType;
import mage.constants.MultiplayerAttackOption;
import mage.constants.Outcome;
import mage.constants.PhaseStep;
import mage.constants.RangeOfInfluence;
import mage.constants.Zone;
import mage.filter.StaticFilters;
import mage.game.FreeForAll;
import mage.game.Game;
import mage.game.GameException;
import mage.game.mulligan.MulliganType;
import mage.util.MultiAmountMessage;
import org.junit.Assert;
import org.junit.Test;
import org.mage.test.player.TestComputerPlayer;
import org.mage.test.player.TestPlayer;
import org.mage.test.serverside.base.impl.CardTestPlayerAPIImpl;

import java.io.FileNotFoundException;
import java.util.List;

/**
 * CR 510.1c-d: each creature gets the combat damage that was assigned to it. If the owner of one of the creatures
 * leaves the game while the damage is being assigned (CR 800.4a), the other creatures keep their share.
 */
public class BlockerLeavesDuringDamageAssignmentTest extends CardTestPlayerAPIImpl {

    @Override
    protected Game createNewGameAndPlayers() throws GameException, FileNotFoundException {
        Game game = new FreeForAll(MultiplayerAttackOption.MULTIPLE, RangeOfInfluence.ALL,
                MulliganType.GAME_DEFAULT.getMulligan(0), 20, 7);
        playerA = createPlayer(game, "PlayerA");
        playerB = createPlayer(game, "PlayerB");
        playerC = createPlayer(game, "PlayerC");
        return game;
    }

    @Override
    protected TestPlayer createNewPlayer(String playerName, RangeOfInfluence rangeOfInfluence) {
        return new AssigningPlayer(new TestComputerPlayer(playerName, rangeOfInfluence));
    }

    /**
     * B controls the first creature, C owns it.
     */
    private void borrowed(TestPlayer controller, int turn) {
        addCard(Zone.BATTLEFIELD, playerC, "Hill Giant"); // 3/3
        addCard(Zone.BATTLEFIELD, controller, "Island", 4);
        addCard(Zone.HAND, controller, "Control Magic");
        castSpell(turn, PhaseStep.PRECOMBAT_MAIN, controller, "Control Magic", "Hill Giant");
    }

    private void attackIntoBorrowedBlocker(String attacker) {
        // turn order: A -> C -> B
        borrowed(playerB, 3);
        addCard(Zone.BATTLEFIELD, playerA, attacker);
        addCard(Zone.HAND, playerB, "Craw Wurm"); // 6/4
        addCard(Zone.BATTLEFIELD, playerB, "Forest", 6);
        castSpell(3, PhaseStep.POSTCOMBAT_MAIN, playerB, "Craw Wurm"); // enters after the giant
        attack(4, playerA, attacker, playerB);
        block(4, playerB, "Hill Giant", attacker);
        block(4, playerB, "Craw Wurm", attacker);
        ((AssigningPlayer) playerA).leaver = playerC;
        setStopAt(4, PhaseStep.POSTCOMBAT_MAIN);
    }

    @Test
    public void test_TheOtherBlockerKeepsItsShare() {
        attackIntoBorrowedBlocker("Kalonian Behemoth"); // 9/9
        setChoiceAmount(playerA, 6, 3);
        execute();

        Assert.assertTrue(playerC.hasLeft());
        assertPermanentCount(playerB, "Hill Giant", 0);
        assertPermanentCount(playerB, "Craw Wurm", 1);
        assertDamageReceived(playerB, "Craw Wurm", 3);
    }

    @Test
    public void test_TheOtherBlockerKeepsItsShare_Trample() {
        attackIntoBorrowedBlocker("Vorstclaw"); // 7/7
        addCustomCardWithAbility("trample", playerA, new SimpleStaticAbility(new GainAbilityAllEffect(
                TrampleAbility.getInstance(), Duration.WhileOnBattlefield, StaticFilters.FILTER_PERMANENT_CREATURE)));
        setChoiceAmount(playerA, 4, 3); // nothing tramples through
        execute();

        Assert.assertTrue(playerC.hasLeft());
        Assert.assertEquals("asked once", 1, ((AssigningPlayer) playerA).asked[0]);
        assertPermanentCount(playerB, "Craw Wurm", 1);
        assertDamageReceived(playerB, "Craw Wurm", 3);
        assertLife(playerB, 20);
    }

    @Test
    public void test_TheOtherAttackerKeepsItsShare() {
        borrowed(playerA, 1);
        addCard(Zone.BATTLEFIELD, playerA, "Craw Wurm"); // 6/4
        addCard(Zone.BATTLEFIELD, playerB, "Brave the Sands"); // can block an additional creature
        addCard(Zone.BATTLEFIELD, playerB, "Vorstclaw"); // 7/7
        attack(4, playerA, "Hill Giant", playerB);
        attack(4, playerA, "Craw Wurm", playerB);
        block(4, playerB, "Vorstclaw", "Hill Giant");
        block(4, playerB, "Vorstclaw", "Craw Wurm");
        ((AssigningPlayer) playerB).leaver = playerC;
        setChoiceAmount(playerB, 4, 3);
        setStopAt(4, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        Assert.assertTrue(playerC.hasLeft());
        assertPermanentCount(playerA, "Craw Wurm", 1);
        assertDamageReceived(playerA, "Craw Wurm", 3);
    }

    static final class AssigningPlayer extends TestPlayer {

        private TestPlayer leaver;
        private final int[] asked;

        private AssigningPlayer(TestComputerPlayer computerPlayer) {
            super(computerPlayer);
            this.asked = new int[1];
        }

        private AssigningPlayer(final AssigningPlayer player) {
            super(player);
            this.leaver = player.leaver;
            this.asked = player.asked;
        }

        @Override
        public AssigningPlayer copy() {
            return new AssigningPlayer(this);
        }

        @Override
        public List<Integer> getMultiAmountWithIndividualConstraints(
                Outcome outcome, List<MultiAmountMessage> messages, int totalMin, int totalMax, MultiAmountType type, Game game
        ) {
            List<Integer> answer = super.getMultiAmountWithIndividualConstraints(outcome, messages, totalMin, totalMax, type, game);
            if (leaver != null) {
                asked[0]++;
                game.concede(leaver.getId());
            }
            return answer;
        }
    }
}
