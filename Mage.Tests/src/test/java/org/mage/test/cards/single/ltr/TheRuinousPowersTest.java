package org.mage.test.cards.single.ltr;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author jimga150
 */
public class TheRuinousPowersTest extends CardTestPlayerBase {

    /**
     * {@link mage.cards.t.TheRuinousPowers The Ruinous Powers}
     * Enchantment
     * At the beginning of your upkeep, choose an opponent at random. Exile the top card of that player’s library.
     * Until end of turn, you may play that card and you may spend mana as though it were mana of any color to cast it.
     * When you cast a spell this way, its owner loses life equal to its mana value.
     */
    private static final String powers = "The Ruinous Powers";

    @Test
    public void test_castWithDamage() {

        addCard(Zone.BATTLEFIELD, playerA, powers, 1);
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 6);
        addCard(Zone.LIBRARY, playerB, "Squee, the Immortal", 1);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Squee, the Immortal");

        skipInitShuffling();
        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertPermanentCount(playerA, "Squee, the Immortal", 1);
        assertLife(playerB, currentGame.getStartingLife() - 3);
    }

    @Test
    public void test_lifeLossUsesTheStackAndCountsX() {

        addCard(Zone.BATTLEFIELD, playerA, powers, 1);
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 6);
        addCard(Zone.LIBRARY, playerB, "Endless One", 1); // {X}

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Endless One");
        setChoice(playerA, "X=4");
        checkStackSize("spell and trigger", 1, PhaseStep.PRECOMBAT_MAIN, playerA, 2);
        checkLife("no life lost yet", 1, PhaseStep.PRECOMBAT_MAIN, playerB, 20);

        skipInitShuffling();
        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertPermanentCount(playerA, "Endless One", 1);
        assertLife(playerB, currentGame.getStartingLife() - 4);
    }

    /**
     * Path of Ancestry leaves a delayed ability behind for the mana it makes. Once the mana is spent, the next event
     * removes it. That event was the life loss, in the middle of the run over the delayed abilities, and the
     * game ended with a ConcurrentModificationException.
     */
    @Test
    public void test_castWithManaThatLeavesADelayedAbility() {

        addCard(Zone.BATTLEFIELD, playerA, powers, 1);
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
