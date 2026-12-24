package org.mage.test.cards.single.mbc;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.counters.CounterType;
import org.junit.Test;
import org.mage.test.player.TestPlayer;
import org.mage.test.serverside.base.CardTestCommander4Players;

/**
 * @author xmage-fork
 */
public class VenserVisionaryTravelerMultiplayerTest extends CardTestCommander4Players {

    private static final String venser = "Venser, Visionary Traveler";

    @Test
    public void testMinusTwoUpToOnePerOpponent() {
        addCard(Zone.BATTLEFIELD, playerA, venser);
        addCard(Zone.BATTLEFIELD, playerA, "Silvercoat Lion");
        addCard(Zone.BATTLEFIELD, playerB, "Grizzly Bears");
        addCard(Zone.BATTLEFIELD, playerC, "Hill Giant");
        addCard(Zone.BATTLEFIELD, playerC, "Sol Ring");
        addCard(Zone.BATTLEFIELD, playerD, "Air Elemental");

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "-2: For each opponent");
        // turn order A, D, C, B
        addTarget(playerA, "Air Elemental");
        addTarget(playerA, "Sol Ring"); // one permanent of C, not two
        addTarget(playerA, TestPlayer.TARGET_SKIP); // nothing from B

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertCounterCount(playerA, venser, CounterType.LOYALTY, 2);
        assertHandCount(playerD, "Air Elemental", 1);
        assertHandCount(playerC, "Sol Ring", 1);
        assertPermanentCount(playerC, "Hill Giant", 1);
        assertPermanentCount(playerB, "Grizzly Bears", 1);
        assertPermanentCount(playerA, "Silvercoat Lion", 1);
    }

    @Test
    public void testCommanderCastFromCommandZoneGetsCounters() {
        addCard(Zone.COMMAND, playerA, "Isamaru, Hound of Konda");
        addCard(Zone.BATTLEFIELD, playerA, venser);
        addCard(Zone.BATTLEFIELD, playerA, "Plains");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Isamaru, Hound of Konda");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertCounterCount(playerA, "Isamaru, Hound of Konda", CounterType.P1P1, 2);
    }
}
