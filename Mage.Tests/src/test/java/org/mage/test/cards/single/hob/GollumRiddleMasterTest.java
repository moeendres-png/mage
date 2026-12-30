package org.mage.test.cards.single.hob;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.counters.CounterType;

import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class GollumRiddleMasterTest extends CardTestPlayerBase {

    @Test
    public void eachModeOnlyOnce() {
        addCard(Zone.HAND, playerA, "Gollum, Riddle Master");
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 2);
        addCard(Zone.BATTLEFIELD, playerB, "Mountain", 8);
        addCard(Zone.HAND, playerB, "Lightning Bolt", 4); // odd
        addCard(Zone.HAND, playerB, "Incinerate", 1); // even
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Gollum, Riddle Master");
        setChoice(playerA, "odd");
        castSpell(2, PhaseStep.UPKEEP, playerB, "Incinerate", playerA);
        waitStackResolved(2, PhaseStep.UPKEEP);
        checkLife("no trigger for even", 2, PhaseStep.UPKEEP, playerA, 20 - 3);
        castSpell(2, PhaseStep.PRECOMBAT_MAIN, playerB, "Lightning Bolt", playerA);
        setModeChoice(playerA, "2");
        waitStackResolved(2, PhaseStep.PRECOMBAT_MAIN);
        castSpell(2, PhaseStep.PRECOMBAT_MAIN, playerB, "Lightning Bolt", playerA);
        setModeChoice(playerA, "1");
        waitStackResolved(2, PhaseStep.PRECOMBAT_MAIN);
        castSpell(2, PhaseStep.PRECOMBAT_MAIN, playerB, "Lightning Bolt", playerA);
        setModeChoice(playerA, "1"); // the draw is the only one left
        waitStackResolved(2, PhaseStep.PRECOMBAT_MAIN);
        castSpell(2, PhaseStep.PRECOMBAT_MAIN, playerB, "Lightning Bolt", playerA); // nothing left

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.BEGIN_COMBAT);
        execute();

        assertLife(playerA, 20 - 3 - 4 * 3 + 2);
        assertLife(playerB, 20 - 2);
        assertCounterCount(playerA, "Gollum, Riddle Master", CounterType.P1P1, 1);
        assertHandCount(playerA, 1);
    }
}
