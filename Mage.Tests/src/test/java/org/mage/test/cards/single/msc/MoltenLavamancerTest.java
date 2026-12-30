package org.mage.test.cards.single.msc;

import mage.constants.PhaseStep;
import mage.constants.Zone;

import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class MoltenLavamancerTest extends CardTestPlayerBase {

    @Test
    public void oneElementalEachOwnTurn() {
        addCard(Zone.BATTLEFIELD, playerA, "Molten Lavamancer");
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 5);
        addCard(Zone.HAND, playerA, "Lightning Bolt", 3);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Lightning Bolt", playerB);
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Lightning Bolt", playerB);
        castSpell(2, PhaseStep.PRECOMBAT_MAIN, playerA, "Lightning Bolt", playerB);

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.BEGIN_COMBAT);
        execute();

        assertLife(playerB, 20 - 9);
        assertPermanentCount(playerA, "Elemental Token", 1);
        assertPowerToughness(playerA, "Molten Lavamancer", 3, 4); // prowess
    }
}
