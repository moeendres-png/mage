package org.mage.test.cards.single.mbc;

import mage.constants.PhaseStep;
import mage.constants.Zone;

import org.junit.Test;
import org.mage.test.serverside.base.CardTestCommanderDuelBase;

/**
 * @author commander-lab
 */
public class SahirVisitorInDarknessCommanderTest extends CardTestCommanderDuelBase {

    @Test
    public void eminenceFromCommandZone() {
        addCard(Zone.COMMAND, playerA, "Sahir, Visitor in Darkness");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertLife(playerA, 40 - 1);
    }
}
