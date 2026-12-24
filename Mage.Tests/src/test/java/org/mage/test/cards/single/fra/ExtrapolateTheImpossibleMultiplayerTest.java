package org.mage.test.cards.single.fra;

import mage.cards.Card;
import mage.cards.repository.CardRepository;
import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestCommander4Players;

import java.util.Collections;

/**
 * @author xmage-fork
 */
public class ExtrapolateTheImpossibleMultiplayerTest extends CardTestCommander4Players {

    @Test
    public void testControllerPicksWhichOpponentChooses() {
        addCard(Zone.HAND, playerA, "Extrapolate the Impossible");
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 2);
        runCode("outside the game", 1, PhaseStep.UPKEEP, playerA, (info, player, game) -> {
            for (String name : new String[]{"Grizzly Bears", "Hill Giant"}) {
                Card card = CardRepository.instance.findCard(name).createCard();
                game.loadCards(Collections.singleton(card), player.getId());
                player.getSideboard().add(card);
            }
        });

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Extrapolate the Impossible");
        setChoice(playerA, true);
        setChoice(playerA, "Grizzly Bears^Hill Giant");
        setChoice(playerA, "PlayerC");
        setChoice(playerC, "Grizzly Bears");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertHandCount(playerA, "Grizzly Bears", 1);
        assertHandCount(playerA, "Hill Giant", 0);
    }
}
