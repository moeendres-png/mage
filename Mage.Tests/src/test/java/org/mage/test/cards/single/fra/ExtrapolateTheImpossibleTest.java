package org.mage.test.cards.single.fra;

import mage.cards.Card;
import mage.cards.repository.CardRepository;
import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

import java.util.Collections;

/**
 * @author xmage-fork
 */
public class ExtrapolateTheImpossibleTest extends CardTestPlayerBase {

    /*
    Extrapolate the Impossible {1}{B} Sorcery
    You may reveal exactly two cards you own with different names from outside the game.
    An opponent chooses one of them. You put that card into your hand.
    */
    private static final String extrapolate = "Extrapolate the Impossible";
    private static final String bears = "Grizzly Bears";
    private static final String giant = "Hill Giant";
    private static final String lion = "Silvercoat Lion";

    private void outsideTheGame(String... names) {
        runCode("outside the game", 1, PhaseStep.UPKEEP, playerA, (info, player, game) -> {
            for (String name : names) {
                Card card = CardRepository.instance.findCard(name).createCard();
                game.loadCards(Collections.singleton(card), player.getId());
                player.getSideboard().add(card);
            }
        });
    }

    private void cast() {
        addCard(Zone.HAND, playerA, extrapolate);
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 2);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, extrapolate);
    }

    private void assertSideboard(int count) {
        runCode("sideboard size", 1, PhaseStep.END_TURN, playerA, (info, player, game) -> {
            org.junit.Assert.assertEquals(info, count, player.getSideboard().size());
        });
    }

    @Test
    public void testOpponentChoosesOneOfTwo() {
        outsideTheGame(bears, giant, lion);
        cast();
        setChoice(playerA, true);
        setChoice(playerA, bears + "^" + giant);
        setChoice(playerA, "PlayerB");
        setChoice(playerB, giant);
        assertSideboard(2);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertHandCount(playerA, giant, 1);
        assertHandCount(playerA, 1);
        assertGraveyardCount(playerA, extrapolate, 1);
    }

    @Test
    public void testDeclined() {
        outsideTheGame(bears, giant);
        cast();
        setChoice(playerA, false);
        assertSideboard(2);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertHandCount(playerA, 0);
    }

    @Test
    public void testNoTwoDifferentNames() {
        outsideTheGame(bears, bears);
        cast();
        assertSideboard(2);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertHandCount(playerA, 0);
    }

    @Test
    public void testOnlyOneCard() {
        outsideTheGame(bears);
        cast();
        assertSideboard(1);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertHandCount(playerA, 0);
    }

    @Test
    public void testSameNameCantBeChosenTwice() {
        outsideTheGame(bears, bears, giant);
        cast();
        setChoice(playerA, true);
        setChoice(playerA, bears + "^" + giant);
        setChoice(playerA, "PlayerB");
        setChoice(playerB, bears);
        assertSideboard(2);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertHandCount(playerA, bears, 1);
        assertHandCount(playerA, 1);
    }
}
