package org.mage.test.cards.single.hob;

import mage.constants.PhaseStep;
import mage.constants.Zone;

import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class RoadsGoEverEverOnTest extends CardTestPlayerBase {

    @Test
    public void plainsAndBoost() {
        skipInitShuffling();
        removeAllCardsFromLibrary(playerA);
        addCard(Zone.LIBRARY, playerA, "Forest", 10);
        addCard(Zone.LIBRARY, playerA, "Plains", 3);
        addCard(Zone.HAND, playerA, "Roads Go Ever, Ever On");
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 2);
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears");
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Roads Go Ever, Ever On");
        addTarget(playerA, "Plains^Plains");
        checkExileCount("two exiled", 1, PhaseStep.BEGIN_COMBAT, playerA, "Plains", 2);
        setChoice(playerA, "Plains", 2); // II, III
        checkExileCount("one back", 3, PhaseStep.BEGIN_COMBAT, playerA, "Plains", 1);
        checkExileCount("both back", 5, PhaseStep.BEGIN_COMBAT, playerA, "Plains", 0);
        attack(7, playerA, "Grizzly Bears");
        addTarget(playerA, "Grizzly Bears");

        setStrictChooseMode(true);
        setStopAt(7, PhaseStep.END_COMBAT);
        execute();

        assertLife(playerA, 20 + 2);
        assertLife(playerB, 20 - 2 - 2);
    }
}
