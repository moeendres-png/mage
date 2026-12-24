package org.mage.test.cards.single.trk;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.counters.CounterType;
import mage.game.permanent.Permanent;
import org.junit.Assert;
import org.junit.Test;
import org.mage.test.player.TestPlayer;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author xmage-fork
 */
public class PeaceInOurTimeTest extends CardTestPlayerBase {

    /*
    Peace in Our Time {3}{W}
    At the beginning of combat on each player's turn, that player may draw a card. If they do,
    they can't attack this turn and you put a peace counter on this enchantment.
    At the beginning of your upkeep, if this enchantment has twelve or more peace counters on it,
    you win the game.
    */
    private static final String peace = "Peace in Our Time";
    private static final String bears = "Grizzly Bears";

    private void checkCanAttack(String name, int turn, PhaseStep step, TestPlayer player, TestPlayer defender, String creature, boolean expected) {
        runCode(name, turn, step, player, (info, p, game) -> {
            Permanent permanent = game.getBattlefield().getAllActivePermanents(p.getId())
                    .stream()
                    .filter(x -> x.getName().equals(creature))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("missing " + creature));
            Assert.assertEquals(info, expected, permanent.canAttack(defender.getId(), game));
        });
    }

    @Test
    public void testDrawStopsAttacking() {
        addCard(Zone.BATTLEFIELD, playerA, peace);
        addCard(Zone.BATTLEFIELD, playerA, bears);

        setChoice(playerA, true); // turn 1: draw
        checkCanAttack("after drawing", 1, PhaseStep.DECLARE_ATTACKERS, playerA, playerB, bears, false);
        setChoice(playerB, false); // turn 2
        setChoice(playerA, false); // turn 3: the restriction is over
        attack(3, playerA, bears, playerB);

        setStrictChooseMode(true);
        setStopAt(3, PhaseStep.END_TURN);
        execute();

        assertCounterCount(playerA, peace, CounterType.PEACE, 1);
        assertHandCount(playerA, 2); // peace draw on turn 1 + draw step on turn 3
        assertLife(playerB, 18);
    }

    @Test
    public void testDecline() {
        addCard(Zone.BATTLEFIELD, playerA, peace);
        addCard(Zone.BATTLEFIELD, playerA, bears);

        setChoice(playerA, false);
        attack(1, playerA, bears, playerB);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertCounterCount(playerA, peace, CounterType.PEACE, 0);
        assertHandCount(playerA, 0);
        assertLife(playerB, 18);
    }

    @Test
    public void testOpponentDrawsOnTheirTurn() {
        addCard(Zone.BATTLEFIELD, playerA, peace);
        addCard(Zone.BATTLEFIELD, playerA, bears);
        addCard(Zone.BATTLEFIELD, playerB, "Hill Giant");

        setChoice(playerA, false);
        setChoice(playerB, true); // that player draws, they can't attack, A gets the counter
        checkCanAttack("B after drawing", 2, PhaseStep.DECLARE_ATTACKERS, playerB, playerA, "Hill Giant", false);
        setChoice(playerA, false);
        attack(3, playerA, bears, playerB);

        setStrictChooseMode(true);
        setStopAt(3, PhaseStep.END_TURN);
        execute();

        assertCounterCount(playerA, peace, CounterType.PEACE, 1);
        assertHandCount(playerB, 2); // draw step and peace
        assertLife(playerB, 18);
    }

    private void creatureEnteringLater(boolean draws) {
        addCard(Zone.BATTLEFIELD, playerA, peace);
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 5);
        addCard(Zone.HAND, playerA, "Raging Goblin"); // haste
        addCard(Zone.HAND, playerA, "Relentless Assault"); // untap, additional combat and main

        setChoice(playerA, draws);
        castSpell(1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Raging Goblin", true);
        castSpell(1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Relentless Assault");
        setChoice(playerA, false); // the additional combat of the same turn

        checkCanAttack("new creature, later combat", 1, PhaseStep.END_TURN, playerA, playerB, "Raging Goblin", !draws);

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.UPKEEP);
        execute();

        assertCounterCount(playerA, peace, CounterType.PEACE, draws ? 1 : 0);
    }

    @Test
    public void testCreatureEnteringLaterAlsoCantAttack() {
        creatureEnteringLater(true);
    }

    @Test
    public void testCreatureEnteringLaterCanAttackWithoutDraw() {
        creatureEnteringLater(false);
    }

    @Test
    public void testCantDrawMeansNoChoice() {
        addCard(Zone.BATTLEFIELD, playerA, peace);
        // Each player can't draw more than one card each turn.
        addCard(Zone.BATTLEFIELD, playerA, "Spirit of the Labyrinth");
        addCard(Zone.BATTLEFIELD, playerB, "Hill Giant");

        setChoice(playerA, false); // turn 1: nothing drawn yet, so the choice is offered
        attack(2, playerB, "Hill Giant", playerA); // turn 2: B already drew, no choice

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.END_TURN);
        execute();

        assertCounterCount(playerA, peace, CounterType.PEACE, 0);
        assertHandCount(playerB, 1);
        assertLife(playerA, 17);
    }

    @Test
    public void testWinWithTwelveCounters() {
        addCard(Zone.BATTLEFIELD, playerA, peace);

        setChoice(playerA, false);
        addCounters(1, PhaseStep.PRECOMBAT_MAIN, playerA, peace, CounterType.PEACE, 12);
        setChoice(playerB, false);

        setStrictChooseMode(true);
        setStopAt(3, PhaseStep.PRECOMBAT_MAIN);
        execute();

        assertWonTheGame(playerA);
    }

    @Test
    public void testElevenCountersDoNotWin() {
        addCard(Zone.BATTLEFIELD, playerA, peace);

        setChoice(playerA, false);
        addCounters(1, PhaseStep.PRECOMBAT_MAIN, playerA, peace, CounterType.PEACE, 11);
        setChoice(playerB, false);
        setChoice(playerA, false);

        setStrictChooseMode(true);
        setStopAt(3, PhaseStep.END_TURN);
        execute();

        assertLife(playerB, 20);
        Assert.assertFalse(currentGame.hasEnded());
    }

    @Test
    public void testCountersRemovedBeforeResolution() {
        addCard(Zone.BATTLEFIELD, playerA, peace);
        // Sacrifice Vampire Hexmage: Remove all counters from target permanent.
        addCard(Zone.BATTLEFIELD, playerB, "Vampire Hexmage");

        setChoice(playerA, false);
        addCounters(1, PhaseStep.PRECOMBAT_MAIN, playerA, peace, CounterType.PEACE, 12);
        setChoice(playerB, false);
        activateAbility(3, PhaseStep.UPKEEP, playerB, "Sacrifice", peace); // with the win trigger on the stack
        setChoice(playerA, false);

        setStrictChooseMode(true);
        setStopAt(3, PhaseStep.END_TURN);
        execute();

        assertGraveyardCount(playerB, "Vampire Hexmage", 1);
        Assert.assertFalse(currentGame.hasEnded());
    }
}
