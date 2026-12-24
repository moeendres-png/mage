package org.mage.test.cards.single.blb;

import mage.abilities.Ability;
import mage.abilities.common.SimpleStaticAbility;
import mage.abilities.costs.mana.ColoredManaCost;
import mage.abilities.effects.common.cost.CostModificationEffectImpl;
import mage.constants.*;
import mage.game.Game;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author xmage-fork
 */
public class HeirloomEpicTest extends CardTestPlayerBase {

    /*
    Heirloom Epic {1}
    {4}, {T}: Draw a card. For each mana in this ability's activation cost, you may tap an untapped creature
    you control rather than pay that mana. Activate only as a sorcery.
    */
    private static final String epic = "Heirloom Epic";
    private static final String draw = "{4}, {T}: Draw a card";
    private static final String tap = "Tap creatures";
    private static final String bears = "Grizzly Bears";
    private static final String giant = "Hill Giant";
    private static final String lion = "Silvercoat Lion";
    private static final String elemental = "Air Elemental";

    private void fourCreatures() {
        addCard(Zone.BATTLEFIELD, playerA, bears);
        addCard(Zone.BATTLEFIELD, playerA, giant);
        addCard(Zone.BATTLEFIELD, playerA, lion);
        addCard(Zone.BATTLEFIELD, playerA, elemental);
    }

    private void payWithCreatures(String... creatures) {
        disableManaAutoPayment(playerA);
        setChoice(playerA, tap);
        for (String creature : creatures) {
            addTarget(playerA, creature);
        }
    }

    @Test
    public void testPayEverythingWithCreatures() {
        addCard(Zone.BATTLEFIELD, playerA, epic);
        fourCreatures();

        checkPlayableAbility("with four creatures", 1, PhaseStep.PRECOMBAT_MAIN, playerA, draw, true);
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, draw);
        payWithCreatures(bears + "^" + giant + "^" + lion + "^" + elemental);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertHandCount(playerA, 1);
        assertTapped(epic, true);
        assertTapped(bears, true);
        assertTapped(giant, true);
        assertTapped(lion, true);
        assertTapped(elemental, true);
    }

    @Test
    public void testPartlyManaPartlyCreaturesWithSummoningSickness() {
        addCard(Zone.BATTLEFIELD, playerA, epic);
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 2);
        addCard(Zone.HAND, playerA, "Memnite");
        addCard(Zone.BATTLEFIELD, playerA, giant);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Memnite", true);
        // float {R}{R}, then tap the new (summoning sick) Memnite and the Giant for the rest
        activateManaAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Add {R}", 2);
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, draw);
        disableManaAutoPayment(playerA);
        setChoice(playerA, "Red", 2);
        payWithCreatures("Memnite^" + giant);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertHandCount(playerA, 1);
        assertTapped("Memnite", true);
        assertTapped(giant, true);
        assertTappedCount("Mountain", true, 2);
    }

    @Test
    public void testAllManaKeepsCreaturesUntapped() {
        addCard(Zone.BATTLEFIELD, playerA, epic);
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 4);
        addCard(Zone.BATTLEFIELD, playerA, bears);

        activateManaAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Add {R}", 4);
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, draw);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertHandCount(playerA, 1);
        assertTapped(bears, false);
    }

    @Test
    public void testNotEnoughAndOnlyOwnUntappedCreatures() {
        addCard(Zone.BATTLEFIELD, playerA, epic);
        addCard(Zone.BATTLEFIELD, playerA, bears);
        addCard(Zone.BATTLEFIELD, playerA, giant);
        addCard(Zone.BATTLEFIELD, playerA, lion);
        addCard(Zone.BATTLEFIELD, playerA, elemental);
        addCard(Zone.BATTLEFIELD, playerB, "Air Elemental", 4);

        attack(1, playerA, elemental, playerB); // tapped afterwards
        checkPlayableAbility("three untapped creatures", 1, PhaseStep.POSTCOMBAT_MAIN, playerA, draw, false);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertTapped(elemental, true);
    }

    @Test
    public void testSorcerySpeedOnly() {
        addCard(Zone.BATTLEFIELD, playerA, epic);
        fourCreatures();

        checkPlayableAbility("own upkeep", 1, PhaseStep.UPKEEP, playerA, draw, false);
        checkPlayableAbility("own combat", 1, PhaseStep.BEGIN_COMBAT, playerA, draw, false);
        checkPlayableAbility("own second main", 1, PhaseStep.POSTCOMBAT_MAIN, playerA, draw, true);
        checkPlayableAbility("opponent's turn", 2, PhaseStep.PRECOMBAT_MAIN, playerA, draw, false);

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.BEGIN_COMBAT);
        execute();
    }

    @Test
    public void testCreaturesDoNotHelpCastingTheArtifact() {
        addCard(Zone.HAND, playerA, epic);
        fourCreatures();

        checkPlayableAbility("cast", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Cast Heirloom Epic", false);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();
    }

    @Test
    public void testSourceItselfCanNotPay() {
        addCard(Zone.BATTLEFIELD, playerA, epic);
        // noncreature artifacts are creatures: Heirloom Epic has to tap itself for {T}
        addCard(Zone.BATTLEFIELD, playerA, "March of the Machines");
        addCard(Zone.BATTLEFIELD, playerA, bears);
        addCard(Zone.BATTLEFIELD, playerA, giant);
        addCard(Zone.BATTLEFIELD, playerA, lion);

        checkPlayableAbility("three other creatures", 1, PhaseStep.PRECOMBAT_MAIN, playerA, draw, false);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();
    }

    @Test
    public void testIncreasedCostCanBePaidWithCreatures() {
        addCard(Zone.BATTLEFIELD, playerA, epic);
        // Activated abilities cost {2} more to activate unless they're mana abilities.
        addCard(Zone.BATTLEFIELD, playerB, "Suppression Field");
        fourCreatures();
        addCard(Zone.BATTLEFIELD, playerA, "Raging Goblin", 2);

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{4}, {T}: Draw");
        payWithCreatures(bears + "^" + giant + "^" + lion + "^" + elemental + "^Raging Goblin^Raging Goblin");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertHandCount(playerA, 1);
        assertTappedCount("Raging Goblin", true, 2);
    }

    @Test
    public void testColoredIncreaseCanBePaidWithCreatures() {
        addCard(Zone.BATTLEFIELD, playerA, epic);
        addCustomCardWithAbility("tax", playerB, new SimpleStaticAbility(new BlueTaxEffect()));
        fourCreatures();
        addCard(Zone.BATTLEFIELD, playerA, "Raging Goblin");

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{4}, {T}: Draw");
        payWithCreatures(bears + "^" + giant + "^" + lion + "^" + elemental + "^Raging Goblin");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertHandCount(playerA, 1);
        assertTapped("Raging Goblin", true);
    }

    // a creature pays one mana: by its own mana ability or by being tapped, never both

    private void checkOffered(boolean expected) {
        checkPlayableAbility("draw", 1, PhaseStep.PRECOMBAT_MAIN, playerA, draw, expected);
        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();
    }

    @Test
    public void testManaCreatureIsNotCountedTwice() {
        addCard(Zone.BATTLEFIELD, playerA, epic);
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 2);
        addCard(Zone.BATTLEFIELD, playerA, "Llanowar Elves");

        checkOffered(false);
    }

    @Test
    public void testManaCreaturesOnlyAreNotCountedTwice() {
        addCard(Zone.BATTLEFIELD, playerA, epic);
        addCard(Zone.BATTLEFIELD, playerA, "Llanowar Elves", 2);

        checkOffered(false);
    }

    @Test
    public void testManaCreatureStillCountsOnce() {
        addCard(Zone.BATTLEFIELD, playerA, epic);
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 3);
        addCard(Zone.BATTLEFIELD, playerA, "Llanowar Elves");

        checkOffered(true);
    }

    @Test
    public void testSummoningSickManaCreatureCanBeTapped() {
        addCard(Zone.BATTLEFIELD, playerA, epic);
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 3);
        addCard(Zone.BATTLEFIELD, playerA, giant);
        addCard(Zone.HAND, playerA, "Llanowar Elves");

        activateManaAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Add {G}");
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Llanowar Elves", true);
        checkPlayableAbility("two mana, two creatures", 1, PhaseStep.PRECOMBAT_MAIN, playerA, draw, true);
        activateManaAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Add {G}", 2);
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, draw);
        // manual payment for the whole game: first the Elves' {G}, then the floating {G}{G}
        setChoice(playerA, "Green", 3);
        payWithCreatures("Llanowar Elves^" + giant);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertHandCount(playerA, 1);
        assertTapped("Llanowar Elves", true);
    }

    @Test
    public void testManaCreatureProducingNothingCanBeTapped() {
        addCard(Zone.BATTLEFIELD, playerA, epic);
        // {T}: Add {G} for each Forest you control.
        addCard(Zone.BATTLEFIELD, playerA, "Rofellos, Llanowar Emissary");
        addCard(Zone.BATTLEFIELD, playerA, bears);
        addCard(Zone.BATTLEFIELD, playerA, giant);
        addCard(Zone.BATTLEFIELD, playerA, lion);

        checkOffered(true);
    }

    @Test
    public void testManaCreatureWithUnusableManaCanBeTapped() {
        addCard(Zone.BATTLEFIELD, playerA, epic);
        // {T}: Add one mana of any color. Spend this mana only to cast creature spells.
        addCard(Zone.BATTLEFIELD, playerA, "Beastcaller Savant");
        addCard(Zone.BATTLEFIELD, playerA, bears);
        addCard(Zone.BATTLEFIELD, playerA, giant);
        addCard(Zone.BATTLEFIELD, playerA, lion);

        checkOffered(true);
    }

    @Test
    public void testManaCreatureWithTwoRestrictedAbilitiesIsNotCountedTwice() {
        addCard(Zone.BATTLEFIELD, playerA, epic);
        // {T}: Add {U} or {1}{U}. Spend this mana only to pay cumulative upkeep costs.
        addCard(Zone.BATTLEFIELD, playerA, "Adarkar Unicorn");
        addCard(Zone.BATTLEFIELD, playerA, bears);

        checkOffered(false);
    }

    @Test
    public void testManaCreatureWithUsableRestrictedManaIsNotCountedTwice() {
        addCard(Zone.BATTLEFIELD, playerA, epic);
        // {T}: Add {C}{C}. Spend this mana only to activate abilities of artifacts.
        addCard(Zone.BATTLEFIELD, playerA, "Soldevi Machinist");
        addCard(Zone.BATTLEFIELD, playerA, bears);

        checkOffered(false);
    }

    @Test
    public void testManaCreatureWithUsableRestrictedMana() {
        addCard(Zone.BATTLEFIELD, playerA, epic);
        addCard(Zone.BATTLEFIELD, playerA, "Soldevi Machinist");
        addCard(Zone.BATTLEFIELD, playerA, bears);
        addCard(Zone.BATTLEFIELD, playerA, giant);

        checkOffered(true);
    }

    @Test
    public void testLandsAndManaCreatureWithUnusableMana() {
        addCard(Zone.BATTLEFIELD, playerA, epic);
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 2);
        addCard(Zone.BATTLEFIELD, playerA, "Beastcaller Savant");
        addCard(Zone.BATTLEFIELD, playerA, bears);

        checkOffered(true);
    }
}

class BlueTaxEffect extends CostModificationEffectImpl {

    BlueTaxEffect() {
        super(Duration.WhileOnBattlefield, Outcome.Detriment, CostModificationType.INCREASE_COST);
        staticText = "activated abilities cost {U} more";
    }

    private BlueTaxEffect(final BlueTaxEffect effect) {
        super(effect);
    }

    @Override
    public BlueTaxEffect copy() {
        return new BlueTaxEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source, Ability abilityToModify) {
        abilityToModify.addManaCostsToPay(new ColoredManaCost(ColoredManaSymbol.U));
        return true;
    }

    @Override
    public boolean applies(Ability abilityToModify, Ability source, Game game) {
        return abilityToModify.getAbilityType() == AbilityType.ACTIVATED_NONMANA;
    }
}
