package org.mage.test.cards.single.jou;

import mage.constants.PhaseStep;
import mage.constants.Zone;

import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class MandateOfPeaceTest extends CardTestPlayerBase {

    @Test
    public void endsCombatPhase() {
        addCard(Zone.HAND, playerA, "Mandate of Peace");
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 2);
        addCard(Zone.BATTLEFIELD, playerB, "Grizzly Bears");
        addCard(Zone.BATTLEFIELD, playerA, "Wall of Junk"); // returns at end of combat after a block
        attack(2, playerB, "Grizzly Bears");
        block(2, playerA, "Wall of Junk", "Grizzly Bears");
        castSpell(2, PhaseStep.DECLARE_BLOCKERS, playerA, "Mandate of Peace");

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.END_TURN);
        execute();

        assertExileCount(playerA, "Mandate of Peace", 1);
        assertPermanentCount(playerA, "Wall of Junk", 1);
    }
}
