package org.mage.test.cards.single.trc;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * Pavel Chekov, First Posting {2}{G}{U} 1/4
 * If you would draw a card, you may instead choose land or nonland and reveal cards from the top of your library
 * until you reveal a card of the chosen kind. Put that card into your hand and put all other cards revealed this way
 * on the bottom of your library in a random order.
 */
public class PavelChekovFirstPostingTest extends CardTestPlayerBase {

    private static final String chekov = "Pavel Chekov, First Posting";

    private void prepare() {
        skipInitShuffling();
        removeAllCardsFromLibrary(playerA);
        // top of the library: two Swamps, then Hill Giant
        addCard(Zone.LIBRARY, playerA, "Hill Giant");
        addCard(Zone.LIBRARY, playerA, "Swamp", 2);
        addCard(Zone.BATTLEFIELD, playerA, chekov);
        addCard(Zone.BATTLEFIELD, playerA, "Island");
        addCard(Zone.HAND, playerA, "Reach Through Mists"); // draw a card
    }

    @Test
    public void testChooseNonland() {
        prepare();

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Reach Through Mists");
        setChoice(playerA, true); // replace the draw
        setChoice(playerA, false); // nonland

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertHandCount(playerA, 1);
        assertHandCount(playerA, "Hill Giant", 1);
        assertLibraryCount(playerA, "Swamp", 2);
    }

    @Test
    public void testDecline() {
        prepare();

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Reach Through Mists");
        setChoice(playerA, false); // normal draw

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertHandCount(playerA, 1);
        assertHandCount(playerA, "Swamp", 1);
    }
}
