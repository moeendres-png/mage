package org.mage.test.cards.single.ltr;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestCommanderDuelBase;

public class TheRuinousPowersCommanderTest extends CardTestCommanderDuelBase {

    /**
     * Path of Ancestry leaves a delayed ability behind for the mana it makes. Once the mana is spent, the next event
     * removes it. That event was the life loss of The Ruinous Powers, in the middle of the run over the delayed
     * abilities, and the game ended with a ConcurrentModificationException.
     */
    @Test
    public void test_castWithManaThatLeavesADelayedAbility() {

        addCard(Zone.COMMAND, playerA, "Ogre Battledriver"); // red, shares no type with Squee
        addCard(Zone.BATTLEFIELD, playerA, "The Ruinous Powers", 1);
        addCard(Zone.BATTLEFIELD, playerA, "Path of Ancestry", 3);
        addCard(Zone.LIBRARY, playerB, "Squee, the Immortal", 1);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Squee, the Immortal");

        skipInitShuffling();
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertPermanentCount(playerA, "Squee, the Immortal", 1);
        assertLife(playerB, currentGame.getStartingLife() - 3);
    }
}
