package org.mage.test.cards.single.msc;

import mage.constants.PhaseStep;
import mage.constants.Zone;

import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class PickUpThePaceTest extends CardTestPlayerBase {

    @Test
    public void exileAndPlay() {
        skipInitShuffling();
        addCard(Zone.BATTLEFIELD, playerA, "Pick Up the Pace");
        addCard(Zone.HAND, playerA, "Raging Goblin"); // haste
        addCard(Zone.BATTLEFIELD, playerA, "Balduvian Barbarians"); // was already there
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 2);
        addCard(Zone.LIBRARY, playerA, "Lightning Bolt");
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Raging Goblin");
        attack(1, playerA, "Raging Goblin");
        castSpell(1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Lightning Bolt", playerB);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertLife(playerB, 20 - 1 - 3);
        assertGraveyardCount(playerA, "Lightning Bolt", 1);
    }

    @Test
    public void onlyWithAttack() {
        skipInitShuffling();
        addCard(Zone.BATTLEFIELD, playerA, "Pick Up the Pace");
        addCard(Zone.HAND, playerA, "Raging Goblin");
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 2);
        addCard(Zone.LIBRARY, playerA, "Lightning Bolt", 3);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Raging Goblin");
        attack(1, playerA, "Raging Goblin");
        checkPlayableAbility("attacked", 1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Cast Lightning Bolt", true);
        checkPlayableAbility("other turn", 2, PhaseStep.PRECOMBAT_MAIN, playerA, "Cast Lightning Bolt", false);

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.BEGIN_COMBAT);
        execute();

        assertExileCount(playerA, "Lightning Bolt", 1);
    }

    @Test
    public void noTriggerForOldCreature() {
        addCard(Zone.BATTLEFIELD, playerA, "Pick Up the Pace");
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears");
        attack(3, playerA, "Grizzly Bears");

        setStrictChooseMode(true);
        setStopAt(3, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertLife(playerB, 20 - 2);
        assertExileCount(playerA, 0);
    }
}
