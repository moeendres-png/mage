package org.mage.test.cards.single.hob;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * Uncover the Moon-Letters {3}{U} Enchantment
 * Whenever you cast a noncreature spell, you may draw X cards, where X is the amount of mana
 * spent to cast that spell. If you do, discard two cards.
 */
public class UncoverTheMoonLettersTest extends CardTestPlayerBase {

    private static final String moonLetters = "Uncover the Moon-Letters";

    @Test
    public void testDrawsManaSpentThenDiscardsTwo() {
        skipInitShuffling();
        removeAllCardsFromLibrary(playerA);
        addCard(Zone.LIBRARY, playerA, "Swamp", 10);
        addCard(Zone.BATTLEFIELD, playerA, moonLetters);
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 4);
        addCard(Zone.HAND, playerA, "Wrath of God"); // {2}{W}{W}

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Wrath of God");
        setChoice(playerA, true); // draw four cards
        setChoice(playerA, "Swamp^Swamp"); // discard

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertHandCount(playerA, 4 - 2);
        assertGraveyardCount(playerA, "Swamp", 2);
        assertGraveyardCount(playerA, "Wrath of God", 1);
    }

    @Test
    public void testDeclineAndCreatureSpell() {
        addCard(Zone.BATTLEFIELD, playerA, moonLetters);
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 2); // one may pay for the Bears
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 2);
        addCard(Zone.HAND, playerA, "Lightning Bolt");
        addCard(Zone.HAND, playerA, "Grizzly Bears");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Grizzly Bears"); // no trigger
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Lightning Bolt", playerB);
        setChoice(playerA, false);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertHandCount(playerA, 0);
        assertLife(playerB, 20 - 3);
        assertPermanentCount(playerA, "Grizzly Bears", 1);
    }

    @Test
    public void testNoManaSpentOffersNoDraw() {
        addCard(Zone.BATTLEFIELD, playerA, moonLetters);
        addCard(Zone.HAND, playerA, "Ornithopter"); // creature
        addCard(Zone.HAND, playerA, "Mox Ruby"); // {0}, noncreature: no choice is asked, nothing is discarded

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Mox Ruby");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertHandCount(playerA, 1);
        assertPermanentCount(playerA, "Mox Ruby", 1);
    }

    @Test
    public void testCantChooseToDrawWhenPlayerCantDraw() {
        // Each opponent can't draw more than one card each turn.
        addCard(Zone.BATTLEFIELD, playerB, "Narset, Parter of Veils");
        addCard(Zone.BATTLEFIELD, playerA, moonLetters);
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 1);
        addCard(Zone.HAND, playerA, "Lightning Bolt");
        addCard(Zone.HAND, playerA, "Swamp", 2);

        // turn 3: the draw step uses up the only draw, so there is no choice
        castSpell(3, PhaseStep.PRECOMBAT_MAIN, playerA, "Lightning Bolt", playerB);

        setStrictChooseMode(true);
        setStopAt(3, PhaseStep.BEGIN_COMBAT);
        execute();

        assertHandCount(playerA, 2 + 1);
        assertGraveyardCount(playerA, "Swamp", 0);
        assertLife(playerB, 20 - 3);
    }

    @Test
    public void testDiscardsAfterReplacedDraw() {
        skipInitShuffling();
        removeAllCardsFromLibrary(playerA);
        addCard(Zone.LIBRARY, playerA, "Swamp", 10);
        // If you would draw a card, instead look at the top three cards of your library,
        // then put one into your hand and the rest into your graveyard.
        addCard(Zone.BATTLEFIELD, playerA, "Underrealm Lich");
        addCard(Zone.BATTLEFIELD, playerA, moonLetters);
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 1);
        addCard(Zone.HAND, playerA, "Lightning Bolt");
        addCard(Zone.HAND, playerA, "Forest", 2);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Lightning Bolt", playerB);
        setChoice(playerA, true); // choose to draw
        addTarget(playerA, "Swamp"); // the Lich's pick
        setChoice(playerA, "Forest^Forest"); // discard

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertHandCount(playerA, "Swamp", 1);
        assertHandCount(playerA, 1);
        assertGraveyardCount(playerA, "Forest", 2);
        assertGraveyardCount(playerA, "Swamp", 2);
        assertLife(playerB, 20 - 3);
    }
}
