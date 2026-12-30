package org.mage.test.cards.single.msc;

import mage.constants.PhaseStep;
import mage.constants.Zone;

import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class VirtualAssistantTest extends CardTestPlayerBase {

    @Test
    public void teamworkSpellCreatesRobot() {
        addCard(Zone.BATTLEFIELD, playerA, "Virtual Assistant");
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 10);
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 10);
        addCard(Zone.HAND, playerA, "Team Tactics", 2);
        addCard(Zone.HAND, playerA, "Lightning Bolt");
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Lightning Bolt", playerB);
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Team Tactics", "Virtual Assistant");
        setChoice(playerA, false); // no teamwork
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        checkPermanentCount("no robot", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Robot Hero Token", 0);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Team Tactics", "Virtual Assistant");
        setChoice(playerA, true); // teamwork
        setChoice(playerA, "Virtual Assistant");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertPermanentCount(playerA, "Robot Hero Token", 1);
    }
}
