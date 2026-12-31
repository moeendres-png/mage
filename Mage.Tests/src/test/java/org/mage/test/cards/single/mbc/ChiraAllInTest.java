package org.mage.test.cards.single.mbc;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.counters.CounterType;

import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class ChiraAllInTest extends CardTestPlayerBase {

    @Test
    public void coinsOnceForAllCoins() {
        addCard(Zone.BATTLEFIELD, playerA, "Chira, All In");
        addCard(Zone.BATTLEFIELD, playerA, "Krark's Thumb"); // two coins instead of one
        addCard(Zone.HAND, playerA, "Stitch in Time"); // flip a coin
        addCard(Zone.BATTLEFIELD, playerA, "Volcanic Island", 3);
        setFlipCoinResult(playerA, false);
        setFlipCoinResult(playerA, false);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Stitch in Time");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertCounterCount(playerA, "Chira, All In", CounterType.P1P1, 1);
        assertPermanentCount(playerA, "Treasure Token", 1);
        assertTappedCount("Treasure Token", true, 1);
    }

    @Test
    public void randomDiscardAndNormalDiscard() {
        addCard(Zone.BATTLEFIELD, playerA, "Chira, All In");
        addCard(Zone.HAND, playerA, "Goblin Lore"); // draw four, then discard three at random
        addCard(Zone.HAND, playerA, "Faithless Looting"); // normal discard
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 3);
        addCard(Zone.HAND, playerA, "Swamp", 2);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Faithless Looting", true);
        setChoice(playerA, "Swamp^Swamp");
        checkPermanentCounters("normal discard", 1, PhaseStep.BEGIN_COMBAT, playerA, "Chira, All In", CounterType.P1P1, 0);
        castSpell(1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Goblin Lore");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertCounterCount(playerA, "Chira, All In", CounterType.P1P1, 1);
    }

    @Test
    public void diceTargetsAndModes() {
        addCard(Zone.BATTLEFIELD, playerA, "Chira, All In");
        addCard(Zone.BATTLEFIELD, playerA, "Bag of Tricks"); // {4}{G}, {T}: Roll a d8
        addCard(Zone.BATTLEFIELD, playerA, "Taiga", 5);
        addCard(Zone.BATTLEFIELD, playerA, "Goblin Test Pilot"); // {T}: 2 damage to any target chosen at random
        addCard(Zone.BATTLEFIELD, playerA, "Darksteel Myr");
        setDieRollResult(playerA, 8);
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{4}{G}, {T}");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        checkPermanentCounters("dice", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Chira, All In", CounterType.P1P1, 1);
        activateAbility(1, PhaseStep.BEGIN_COMBAT, playerA, "{T}: {this} deals 2 damage");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertCounterCount(playerA, "Chira, All In", CounterType.P1P1, 2);
        assertPermanentCount(playerA, "Treasure Token", 2);
    }

    @Test
    public void randomMode() {
        addCard(Zone.BATTLEFIELD, playerA, "Chira, All In");
        // Cult of Skaro chooses one of four targetless modes at random when it attacks,
        // so strict choose mode never fails on a random mode that needs a target.
        addCard(Zone.BATTLEFIELD, playerA, "Cult of Skaro");
        addCard(Zone.BATTLEFIELD, playerA, "Fervor");
        attack(1, playerA, "Cult of Skaro", playerB);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertCounterCount(playerA, "Chira, All In", CounterType.P1P1, 1);
    }
}
