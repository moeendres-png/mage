package org.mage.test.multiplayer;

import mage.constants.MultiplayerAttackOption;
import mage.constants.PhaseStep;
import mage.constants.RangeOfInfluence;
import mage.constants.Zone;
import mage.game.FreeForAll;
import mage.game.Game;
import mage.game.GameException;
import mage.game.mulligan.MulliganType;
import mage.game.permanent.Permanent;
import org.junit.Assert;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestMultiPlayerBase;

import java.io.FileNotFoundException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Object ids are random in every game, so an effect that walks a hash based set or map acts in another
 * order each time and a replay from the same seed diverges. The order has to come from the game instead.
 */
public class CollectionOrderDeterminismTest extends CardTestMultiPlayerBase {

    @Override
    protected Game createNewGameAndPlayers() throws GameException, FileNotFoundException {
        Game game = new FreeForAll(MultiplayerAttackOption.MULTIPLE, RangeOfInfluence.ALL, MulliganType.GAME_DEFAULT.getMulligan(0), 40, 7);
        playerA = createPlayer(game, "PlayerA");
        playerB = createPlayer(game, "PlayerB");
        playerC = createPlayer(game, "PlayerC");
        playerD = createPlayer(game, "PlayerD");
        return game;
    }

    private List<String> inCreateOrder(Predicate<Permanent> filter, Function<Permanent, String> value) {
        return currentGame
                .getBattlefield()
                .getAllActivePermanents()
                .stream()
                .filter(filter)
                .sorted(Comparator.comparingInt(Permanent::getCreateOrder))
                .map(value)
                .collect(Collectors.toList());
    }

    // set of cards moved to the battlefield
    @Test
    public void test_CardsEnterInGraveyardOrder() {
        List<String> creatures = Arrays.asList(
                "Grizzly Bears", "Silvercoat Lion", "Runeclaw Bear", "Pillarfield Ox", "Hill Giant", "Centaur Courser"
        );
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 6);
        addCard(Zone.HAND, playerA, "Pyrrhic Revival");
        creatures.forEach(name -> addCard(Zone.GRAVEYARD, playerA, name));

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Pyrrhic Revival");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        Assert.assertEquals(
                creatures, inCreateOrder(p -> creatures.contains(p.getName()), Permanent::getName)
        );
    }

    // map from player to amount, walked to create tokens
    @Test
    public void test_TokensAreCreatedInPermanentOrder() {
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 5);
        addCard(Zone.HAND, playerA, "March of Souls");
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears");
        addCard(Zone.BATTLEFIELD, playerB, "Grizzly Bears");
        addCard(Zone.BATTLEFIELD, playerC, "Grizzly Bears");
        addCard(Zone.BATTLEFIELD, playerD, "Grizzly Bears");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "March of Souls");

        List<String>[] before = new List[1];
        runCode("remember the creature order", 1, PhaseStep.UPKEEP, playerA, (info, player, game) -> before[0] = game
                .getBattlefield()
                .getAllActivePermanents()
                .stream()
                .filter(p -> p.getName().equals("Grizzly Bears"))
                .map(p -> game.getPlayer(p.getControllerId()).getName())
                .collect(Collectors.toList()));

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        Assert.assertEquals(4, before[0].size());
        Assert.assertEquals(
                before[0],
                inCreateOrder(p -> p.getName().equals("Spirit Token"), p -> currentGame.getPlayer(p.getControllerId()).getName())
        );
    }
}
