package org.mage.test.cards.single.mbc;

import mage.constants.PhaseStep;
import mage.constants.Zone;

import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class JabsMistressOfMockeryTest extends CardTestPlayerBase {

    @Test
    public void onlyPermanentsNotOwned() {
        addCard(Zone.BATTLEFIELD, playerA, "Jabs, Mistress of Mockery");
        addCard(Zone.BATTLEFIELD, playerA, "Soul Warden"); // own: triggers once
        addCard(Zone.BATTLEFIELD, playerB, "Essence Warden"); // same ability, not owned: twice
        addCard(Zone.HAND, playerA, "Act of Treason");
        addCard(Zone.HAND, playerA, "Memnite");
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 3);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Act of Treason", "Essence Warden");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Memnite");
        setChoice(playerA, "Whenever another creature enters", 2); // order of the triggers

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertLife(playerA, 20 + 1 + 2);
    }
}
