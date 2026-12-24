package org.mage.test.cards.single.mbc;

import mage.abilities.keyword.FlyingAbility;
import mage.abilities.keyword.TrampleAbility;
import mage.cards.decks.Deck;
import mage.cards.repository.CardRepository;
import mage.constants.CardType;
import mage.constants.PhaseStep;
import mage.constants.SubType;
import mage.constants.Zone;
import mage.counters.CounterType;
import mage.deck.Commander;
import mage.game.permanent.Permanent;
import org.junit.Assert;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author xmage-fork
 */
public class ThomilTheDestroyerTest extends CardTestPlayerBase {

    /*
    Thomil, the Destroyer {3}{B}{B} loyalty 4
    +2: Create a 2/2 black Zombie creature token.
    0: You may sacrifice a creature. If you do, add {B}{B}{B}.
    −5: Create a Lord of the Pit token. (It's a {4}{B}{B}{B} 7/7 Demon creature with flying, trample, and
    "At the beginning of your upkeep, sacrifice another creature. If you can't, this token deals 7 damage to you.")
    Thomil, the Destroyer can be your commander.
    */
    private static final String thomil = "Thomil, the Destroyer";
    private static final String lord = "Lord of the Pit";
    private static final String bears = "Grizzly Bears";

    @Test
    public void testPlusTwoCreatesZombie() {
        addCard(Zone.BATTLEFIELD, playerA, thomil);

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "+2: Create");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertCounterCount(playerA, thomil, CounterType.LOYALTY, 6);
        assertPermanentCount(playerA, "Zombie Token", 1);
        assertPowerToughness(playerA, "Zombie Token", 2, 2);
    }

    @Test
    public void testZeroWithSacrificeAddsThreeBlack() {
        addCard(Zone.BATTLEFIELD, playerA, thomil);
        addCard(Zone.BATTLEFIELD, playerA, bears);

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "0: You may");
        setChoice(playerA, true); // sacrifice
        setChoice(playerA, bears);
        checkManaPool("not a mana ability, BBB after resolving", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "B", 0);
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        checkManaPool("three black", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "B", 3);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertGraveyardCount(playerA, bears, 1);
        assertCounterCount(playerA, thomil, CounterType.LOYALTY, 4);
    }

    @Test
    public void testZeroDeclined() {
        addCard(Zone.BATTLEFIELD, playerA, thomil);
        addCard(Zone.BATTLEFIELD, playerA, bears);

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "0: You may");
        setChoice(playerA, false);
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        checkManaPool("no mana", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "B", 0);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertPermanentCount(playerA, bears, 1);
    }

    @Test
    public void testZeroWithoutCreature() {
        addCard(Zone.BATTLEFIELD, playerA, thomil);
        addCard(Zone.BATTLEFIELD, playerB, bears); // not yours to sacrifice

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "0: You may");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        checkManaPool("no mana", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "B", 0);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertPermanentCount(playerB, bears, 1);
    }

    private void createLord() {
        addCard(Zone.BATTLEFIELD, playerA, thomil);
        addCounters(1, PhaseStep.UPKEEP, playerA, thomil, CounterType.LOYALTY, 1);
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "-5: Create");
    }

    @Test
    public void testLordOfThePitToken() {
        createLord();

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertGraveyardCount(playerA, thomil, 1); // 0 loyalty
        assertPermanentCount(playerA, lord, 1);
        assertPowerToughness(playerA, lord, 7, 7);
        assertAbility(playerA, lord, FlyingAbility.getInstance(), true);
        assertAbility(playerA, lord, TrampleAbility.getInstance(), true);
        Permanent token = getPermanent(lord, playerA);
        Assert.assertTrue(token.isCreature(currentGame));
        Assert.assertTrue(token.hasSubtype(SubType.DEMON, currentGame));
        Assert.assertTrue(token.getColor(currentGame).isBlack());
        Assert.assertEquals(7, token.getManaValue());
        assertType(lord, CardType.CREATURE, true);
    }

    @Test
    public void testLordUpkeepWithoutOtherCreature() {
        createLord();

        setStrictChooseMode(true);
        setStopAt(3, PhaseStep.PRECOMBAT_MAIN);
        execute();

        assertLife(playerA, 20 - 7);
        assertPermanentCount(playerA, lord, 1);
    }

    @Test
    public void testLordUpkeepSacrificesOtherCreature() {
        createLord();
        addCard(Zone.BATTLEFIELD, playerA, bears);
        setChoice(playerA, bears);

        setStrictChooseMode(true);
        setStopAt(3, PhaseStep.PRECOMBAT_MAIN);
        execute();

        assertLife(playerA, 20);
        assertGraveyardCount(playerA, bears, 1);
        assertPermanentCount(playerA, lord, 1);
    }

    @Test
    public void testCanBeYourCommander() {
        Deck deck = new Deck();
        for (int i = 0; i < 99; i++) {
            deck.getCards().add(CardRepository.instance.findCard("Swamp").createCard());
        }
        deck.getSideboard().add(CardRepository.instance.findCard(thomil).createCard());
        Commander validator = new Commander();
        Assert.assertTrue(validator.getErrorsListInfo(), validator.validate(deck));
    }
}
