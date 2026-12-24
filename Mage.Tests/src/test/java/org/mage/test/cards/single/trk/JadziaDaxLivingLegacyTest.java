package org.mage.test.cards.single.trk;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.counters.CounterType;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author xmage-fork
 */
public class JadziaDaxLivingLegacyTest extends CardTestPlayerBase {

    /*
    Jadzia Dax, Living Legacy {1}{G} 0/1
    At the beginning of your first main phase, put a +1/+1 counter on Jadzia Dax,
    then add an amount of {G} equal to the number of counters on her.
    Transfer Symbiont — {2}{G}, Discard this card: Put two +1/+1 counters on target creature.
    */
    private static final String jadzia = "Jadzia Dax, Living Legacy";

    @Test
    public void testFirstMainAddsManaForCounters() {
        addCard(Zone.BATTLEFIELD, playerA, jadzia);

        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN, playerA);
        checkManaPool("one counter", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "G", 1);
        // second own turn: two counters; nothing on the opponent's turn
        checkPermanentCounters("opponent turn", 2, PhaseStep.PRECOMBAT_MAIN, playerA, jadzia, CounterType.P1P1, 1);
        checkManaPool("opponent turn", 2, PhaseStep.PRECOMBAT_MAIN, playerA, "G", 0);
        waitStackResolved(3, PhaseStep.PRECOMBAT_MAIN, playerA);
        checkManaPool("two counters", 3, PhaseStep.PRECOMBAT_MAIN, playerA, "G", 2);

        setStrictChooseMode(true);
        setStopAt(3, PhaseStep.BEGIN_COMBAT);
        execute();

        assertCounterCount(playerA, jadzia, CounterType.P1P1, 2);
        assertPowerToughness(playerA, jadzia, 2, 3);
    }

    @Test
    public void testManaCountsEveryKindOfCounter() {
        addCard(Zone.BATTLEFIELD, playerA, jadzia);
        addCounters(1, PhaseStep.UPKEEP, playerA, jadzia, CounterType.P1P1, 2);
        addCounters(1, PhaseStep.UPKEEP, playerA, jadzia, CounterType.CHARGE, 1);

        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN, playerA);
        checkManaPool("3 +1/+1 and 1 charge", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "G", 4);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertCounterCount(playerA, jadzia, CounterType.P1P1, 3);
    }

    @Test
    public void testCountersRemovedInResponse() {
        addCard(Zone.BATTLEFIELD, playerA, jadzia);
        // Sacrifice Vampire Hexmage: Remove all counters from target permanent.
        addCard(Zone.BATTLEFIELD, playerB, "Vampire Hexmage");
        addCounters(1, PhaseStep.UPKEEP, playerA, jadzia, CounterType.P1P1, 3);

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerB, "Sacrifice", jadzia);
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN, playerA);
        checkManaPool("only the new counter", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "G", 1);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertCounterCount(playerA, jadzia, CounterType.P1P1, 1);
    }

    @Test
    public void testLeftBattlefieldUsesLastKnownCounters() {
        addCard(Zone.BATTLEFIELD, playerA, jadzia);
        addCard(Zone.HAND, playerB, "Swords to Plowshares");
        addCard(Zone.BATTLEFIELD, playerB, "Plains");
        addCounters(1, PhaseStep.UPKEEP, playerA, jadzia, CounterType.P1P1, 2);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerB, "Swords to Plowshares", jadzia);
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN, playerA);
        checkManaPool("last known counters, no new one", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "G", 2);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertExileCount(playerA, jadzia, 1);
    }

    @Test
    public void testDoublingSeason() {
        addCard(Zone.BATTLEFIELD, playerA, jadzia);
        addCard(Zone.BATTLEFIELD, playerA, "Doubling Season");

        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN, playerA);
        checkManaPool("two counters", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "G", 2);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertCounterCount(playerA, jadzia, CounterType.P1P1, 2);
    }

    @Test
    public void testTransferSymbiontFromHand() {
        addCard(Zone.HAND, playerA, jadzia);
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 3);
        addCard(Zone.BATTLEFIELD, playerB, "Grizzly Bears");

        // instant speed and any creature
        activateAbility(2, PhaseStep.PRECOMBAT_MAIN, playerA, "<i>Transfer Symbiont</i>", "Grizzly Bears");

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.BEGIN_COMBAT);
        execute();

        assertGraveyardCount(playerA, jadzia, 1);
        assertHandCount(playerA, jadzia, 0);
        assertCounterCount(playerB, "Grizzly Bears", CounterType.P1P1, 2);
        assertPowerToughness(playerB, "Grizzly Bears", 4, 4);
    }
}
