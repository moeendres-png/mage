package org.mage.test.commander.duel;

import mage.MageObject;
import mage.cards.Card;
import mage.constants.CommanderCardType;
import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.game.Game;
import mage.game.GameCommanderImpl;
import mage.game.GameException;
import org.junit.Assert;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestCommanderDuelBase;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * A player with two commanders (partner, background, Doctor) chooses among them, e.g. for Command Beacon.
 * The order must not come from random card ids or from the identity hash of the cards, otherwise the same seed
 * plays different games.
 */
public class CommanderCardsOrderTest extends CardTestCommanderDuelBase {

    private static final String[] MORE = {
            "Grizzly Bears", "Silvercoat Lion", "Hill Giant", "Goblin Piker",
            "Pillarfield Ox", "Coral Merfolk", "Walking Corpse", "Runeclaw Bear"
    };

    @Override
    protected Game createNewGameAndPlayers() throws GameException, FileNotFoundException {
        setDecknamePlayerA("CommanderDuel_Partners.dck"); // Ishai, Ojutai Dragonspeaker and Thrasios, Triton Hero
        return super.createNewGameAndPlayers();
    }

    private static List<String> names(Collection<Card> cards) {
        return cards.stream().map(MageObject::getName).collect(Collectors.toList());
    }

    /**
     * Two commanders are in the right order by chance in half of the runs, so the test declares eight more.
     */
    @Test
    public void test_CommandersKeepTheirOrder() {
        for (String name : MORE) {
            addCard(Zone.HAND, playerA, name);
        }
        List<String> expected = new ArrayList<>(Arrays.asList(MORE));

        runCode("order", 1, PhaseStep.PRECOMBAT_MAIN, playerA, (info, player, game) -> {
            List<UUID> declared = new ArrayList<>();
            for (String name : MORE) {
                for (Card card : player.getHand().getCards(game)) {
                    if (card.getName().equals(name)) {
                        player.addCommanderId(card.getId());
                        declared.add(card.getId());
                    }
                }
            }
            Assert.assertEquals("from any zone", expected,
                    names(game.getCommanderCardsFromAnyZones(player, CommanderCardType.ANY, Zone.HAND)));
            List<UUID> ids = new ArrayList<>(game.getCommandersIds(player, CommanderCardType.ANY, false));
            ids.retainAll(declared);
            Assert.assertEquals("ids", declared, ids);
            ids = new ArrayList<>(player.copy().getCommandersIds());
            ids.retainAll(declared);
            Assert.assertEquals("ids after a copy of the player", declared, ids);

            for (UUID id : declared) {
                ((GameCommanderImpl) game).initCommander(game.getCard(id), player);
            }
            List<String> inCommandZone = names(game.getCommanderCardsFromCommandZone(player, CommanderCardType.ANY));
            Assert.assertEquals("two more from the deck", MORE.length + 2, inCommandZone.size());
            inCommandZone.retainAll(expected);
            Assert.assertEquals("from the command zone", expected, inCommandZone);
        });

        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();
    }
}
