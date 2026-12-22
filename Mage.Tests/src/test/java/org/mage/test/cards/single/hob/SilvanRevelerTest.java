package org.mage.test.cards.single.hob;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * Silvan Reveler {2}{G}{U} 3/2
 * When this creature enters, draw a card, then discard a card. If you discard a land card this way,
 * put it from your graveyard onto the battlefield tapped.
 * Landfall -- Whenever a land you control enters, you may pay {1}{G}{U}. If you do, return this card
 * from your graveyard to your hand.
 */
public class SilvanRevelerTest extends CardTestPlayerBase {

    private static final String reveler = "Silvan Reveler";

    private void prepare() {
        skipInitShuffling();
        removeAllCardsFromLibrary(playerA);
        addCard(Zone.LIBRARY, playerA, "Swamp", 5);
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 5);
        addCard(Zone.BATTLEFIELD, playerA, "Island", 3);
    }

    @Test
    public void testDiscardedLandEntersTapped() {
        prepare();
        addCard(Zone.HAND, playerA, reveler);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, reveler);
        // the drawn Swamp is the only card in hand and is discarded

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertHandCount(playerA, 0);
        assertGraveyardCount(playerA, 0);
        assertPermanentCount(playerA, "Swamp", 1);
        assertTapped("Swamp", true);
    }

    @Test
    public void testDiscardedNonlandStaysInGraveyard() {
        prepare();
        addCard(Zone.HAND, playerA, reveler);
        addCard(Zone.HAND, playerA, "Lightning Bolt");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, reveler);
        setChoice(playerA, "Lightning Bolt"); // discard

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertGraveyardCount(playerA, "Lightning Bolt", 1);
        assertPermanentCount(playerA, "Swamp", 0);
        assertHandCount(playerA, "Swamp", 1);
    }

    @Test
    public void testLandfallReturnsFromGraveyard() {
        addCard(Zone.BATTLEFIELD, playerA, "Forest");
        addCard(Zone.BATTLEFIELD, playerA, "Island");
        addCard(Zone.GRAVEYARD, playerA, reveler);
        addCard(Zone.HAND, playerA, "Mountain");

        playLand(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Mountain");
        setChoice(playerA, true); // pay {1}{G}{U}

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertHandCount(playerA, reveler, 1);
        assertGraveyardCount(playerA, 0);
        assertTapped("Forest", true);
        assertTapped("Island", true);
        assertTapped("Mountain", true);
    }

    @Test
    public void testLandfallDoesNothingOnBattlefield() {
        prepare();
        addCard(Zone.BATTLEFIELD, playerA, reveler);
        addCard(Zone.HAND, playerA, "Mountain");

        playLand(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Mountain");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertPermanentCount(playerA, reveler, 1);
    }
}
