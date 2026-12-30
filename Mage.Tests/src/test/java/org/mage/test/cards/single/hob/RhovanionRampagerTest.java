package org.mage.test.cards.single.hob;

import mage.constants.PhaseStep;
import mage.constants.Zone;

import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class RhovanionRampagerTest extends CardTestPlayerBase {

    @Test
    public void countersAndAmass() {
        addCard(Zone.BATTLEFIELD, playerA, "Rhovanion Rampager");
        addCard(Zone.BATTLEFIELD, playerA, "Hill Giant");
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 2);
        addCard(Zone.HAND, playerA, "Go for the Throat");
        attack(1, playerA, "Rhovanion Rampager");
        setChoice(playerA, true);
        setChoice(playerA, "Hill Giant");
        checkPT("three counters", 1, PhaseStep.DECLARE_BLOCKERS, playerA, "Rhovanion Rampager", 6, 5);
        castSpell(1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Go for the Throat", "Rhovanion Rampager");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertLife(playerB, 20 - 6);
        assertGraveyardCount(playerA, "Hill Giant", 1);
        assertPowerToughness(playerA, "Goblin Army Token", 6, 6);
    }
}
