package org.mage.test.cards.single.hob;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.counters.CounterType;

import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class GalionElvenkingsButlerTest extends CardTestPlayerBase {

    @Test
    public void otherCreatureGetsHisPowerAndToughness() {
        addCard(Zone.BATTLEFIELD, playerA, "Galion, Elvenking's Butler");
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears");
        addCard(Zone.HAND, playerA, "Giant Growth");
        addCard(Zone.BATTLEFIELD, playerA, "Forest");
        attack(1, playerA, "Galion, Elvenking's Butler");
        addTarget(playerA, "Grizzly Bears");
        // the values are locked in
        castSpell(1, PhaseStep.DECLARE_BLOCKERS, playerA, "Giant Growth", "Galion, Elvenking's Butler");
        checkPT("until end of turn", 2, PhaseStep.UPKEEP, playerA, "Grizzly Bears", 2, 2);

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.UPKEEP);
        execute();

        assertLife(playerB, 20 - 7);
    }

    @Test
    public void basePowerDuringTurn() {
        addCard(Zone.BATTLEFIELD, playerA, "Galion, Elvenking's Butler");
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears");
        addCounters(1, PhaseStep.UPKEEP, playerA, "Grizzly Bears", CounterType.P1P1, 1);
        attack(1, playerA, "Galion, Elvenking's Butler");
        addTarget(playerA, "Grizzly Bears");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_COMBAT);
        execute();

        assertPowerToughness(playerA, "Grizzly Bears", 5, 5);
    }
}
