package org.mage.test.cards.single.tla;

import mage.constants.PhaseStep;
import mage.constants.Zone;

import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class AzulaCunningUsurperTest extends CardTestPlayerBase {

    @Test
    public void castExiledCardWithAnyManaAsInstant() {
        addCard(Zone.HAND, playerA, "Azula, Cunning Usurper");
        addCard(Zone.BATTLEFIELD, playerA, "Underground Sea", 9);
        addCard(Zone.BATTLEFIELD, playerB, "Grizzly Bears");
        addCard(Zone.GRAVEYARD, playerB, "Hill Giant");
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Azula, Cunning Usurper");
        addTarget(playerA, playerB);
        setChoice(playerB, "Grizzly Bears");
        setChoice(playerB, "Hill Giant");
        castSpell(1, PhaseStep.BEGIN_COMBAT, playerA, "Grizzly Bears");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_COMBAT);
        execute();

        assertPermanentCount(playerA, "Grizzly Bears", 1);
        assertExileCount(playerB, "Hill Giant", 1);
    }
}
