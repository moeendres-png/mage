package org.mage.test.cards.single.fra;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.counters.CounterType;
import org.junit.Test;
import org.mage.test.player.TestPlayer;
import org.mage.test.serverside.base.CardTestCommander4Players;

/**
 * Four-player checks for Sanctum Lurker and Jace's Machinations.
 * Turn order: A -> D -> C -> B
 */
public class JaceSupportMultiplayerTest extends CardTestCommander4Players {

    @Test
    public void test_SanctumLurker_DamagesEachOpponent() {
        // Planeswalkers you control have "[+2]: This planeswalker deals 1 damage to each opponent and you gain 1 life."
        addCard(Zone.BATTLEFIELD, playerA, "Sanctum Lurker");
        addCard(Zone.BATTLEFIELD, playerA, "Liliana of the Veil"); // starting loyalty 3
        addCard(Zone.BATTLEFIELD, playerD, "Jace Beleren"); // starting loyalty 3, "+2: Each player draws a card"

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "+2: This planeswalker deals 1 damage to each opponent");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        // other players' planeswalkers don't get the ability
        checkPlayableAbility("own ability only", 2, PhaseStep.PRECOMBAT_MAIN, playerD, "+2: Each player draws", true);
        checkPlayableAbility("no gained ability", 2, PhaseStep.PRECOMBAT_MAIN, playerD, "+2: This planeswalker deals", false);

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.END_TURN);
        execute();

        assertCounterCount(playerA, "Liliana of the Veil", CounterType.LOYALTY, 3 + 2);
        assertLife(playerA, 20 + 1);
        assertLife(playerB, 20 - 1);
        assertLife(playerC, 20 - 1);
        assertLife(playerD, 20 - 1);
    }

    @Test
    public void test_JacesMachinations_OnlyOneActivationEachTurn() {
        // 606.3: the loyalty abilities of a permanent can be activated only if none of them was activated that turn
        addCard(Zone.BATTLEFIELD, playerA, "Island", 3);
        addCard(Zone.HAND, playerA, "Jace's Machinations");
        addCard(Zone.BATTLEFIELD, playerC, "Jace Beleren"); // another player's Jace

        // turn 2 is playerD's turn
        castSpell(2, PhaseStep.UPKEEP, playerA, "Jace's Machinations");
        waitStackResolved(2, PhaseStep.UPKEEP);
        checkPlayableAbility("other player's Jace not affected", 2, PhaseStep.DRAW, playerC, "+2:", false);
        checkPlayableAbility("before the activation", 2, PhaseStep.DRAW, playerA, "-3:", true);
        checkHandCount("only the draw of turn 1", 2, PhaseStep.DRAW, playerA, 1);
        activateAbility(2, PhaseStep.DRAW, playerA, "-3: Draw a card");
        waitStackResolved(2, PhaseStep.DRAW);
        checkPlayableAbility("already activated this turn", 2, PhaseStep.PRECOMBAT_MAIN, playerA, "-3:", false);
        checkPlayableAbility("already activated this turn", 2, PhaseStep.PRECOMBAT_MAIN, playerA, "-1:", false);
        // turn 3 is playerC's turn, the effect is over
        checkPlayableAbility("effect is over", 3, PhaseStep.PRECOMBAT_MAIN, playerA, "-3:", false);

        setStrictChooseMode(true);
        setStopAt(3, PhaseStep.END_TURN);
        execute();

        assertCounterCount(playerA, "Jace", CounterType.LOYALTY, 8 - 3);
        assertHandCount(playerA, 1 + 1); // turn 1 and the token
    }

    @Test
    public void test_SanctumLurker_JaceTokenWithZeroLoyaltyStays() {
        // the empowered token pays its last counter and stays, then loses the protection with Sanctum Lurker
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 3);
        addCard(Zone.HAND, playerA, "Sanctum Lurker"); // {2}{B}, empower Jace 1
        addCard(Zone.LIBRARY, playerA, "Swamp", 5);
        addCard(Zone.BATTLEFIELD, playerD, "Mountain");
        addCard(Zone.HAND, playerD, "Lightning Bolt");
        skipInitShuffling();

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Sanctum Lurker");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "-1: Surveil 1");
        addTarget(playerA, TestPlayer.TARGET_SKIP); // surveil: keep on top
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        checkPermanentCount("stays with 0 loyalty", 1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Jace", 1);
        checkPermanentCounters("0 loyalty", 1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Jace", CounterType.LOYALTY, 0);

        castSpell(2, PhaseStep.PRECOMBAT_MAIN, playerD, "Lightning Bolt", "Sanctum Lurker");

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.END_TURN);
        execute();

        assertGraveyardCount(playerA, "Sanctum Lurker", 1);
        assertPermanentCount(playerA, "Jace", 0);
    }
}
