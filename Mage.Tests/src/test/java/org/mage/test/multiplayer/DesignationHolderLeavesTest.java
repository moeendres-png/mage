package org.mage.test.multiplayer;

import mage.constants.MultiplayerAttackOption;
import mage.constants.PhaseStep;
import mage.constants.RangeOfInfluence;
import mage.constants.Zone;
import mage.game.FreeForAll;
import mage.game.Game;
import mage.game.GameException;
import mage.game.mulligan.MulliganType;
import org.junit.Assert;
import org.junit.Test;
import org.mage.test.player.TestPlayer;
import org.mage.test.serverside.base.impl.CardTestPlayerAPIImpl;

import java.io.FileNotFoundException;
import java.util.UUID;

/**
 * CR 726.4 (the monarch) and CR 727.4 (the initiative), Comprehensive Rules of 2026-11-06: if the holder leaves
 * the game, the active player gets the designation. If the active player is leaving the game or if there is no
 * active player (CR 800.4j), the next player in turn order gets it.
 * <p>
 * Turn order: A -> D -> C -> B
 */
public class DesignationHolderLeavesTest extends CardTestPlayerAPIImpl {

    @Override
    protected Game createNewGameAndPlayers() throws GameException, FileNotFoundException {
        Game game = new FreeForAll(MultiplayerAttackOption.MULTIPLE, RangeOfInfluence.ALL,
                MulliganType.GAME_DEFAULT.getMulligan(0), 20, 7);
        playerA = createPlayer(game, "PlayerA");
        playerB = createPlayer(game, "PlayerB");
        playerC = createPlayer(game, "PlayerC");
        playerD = createPlayer(game, "PlayerD");
        return game;
    }

    private void giveBoth(TestPlayer holder) {
        runCode("monarch and initiative", 1, PhaseStep.UPKEEP, playerA, (info, player, game) -> {
            game.setMonarchId(null, holder.getId());
            game.takeInitiative(null, holder.getId());
        });
    }

    private void assertHolder(TestPlayer expected) {
        Assert.assertEquals("monarch", expected.getName(), nameOf(currentGame.getMonarchId()));
        Assert.assertEquals("initiative", expected.getName(), nameOf(currentGame.getInitiativeId()));
    }

    private String nameOf(UUID playerId) {
        return playerId == null ? null : currentGame.getPlayer(playerId).getName();
    }

    /** The active player and the holder die to the same spell. */
    @Test
    public void test_ActivePlayerAndHolderLoseTogether() {
        giveBoth(playerD);
        setLife(playerA, 4);
        setLife(playerD, 4);
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 2);
        addCard(Zone.HAND, playerA, "Flame Rift"); // 4 damage to each player

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Flame Rift");
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        Assert.assertTrue(playerA.hasLeft());
        Assert.assertTrue(playerD.hasLeft());
        assertHolder(playerC);
    }

    /** CR 800.4j: the turn goes on without an active player. */
    @Test
    public void test_HolderLeavesAfterTheActivePlayer() {
        giveBoth(playerD);
        concede(1, PhaseStep.PRECOMBAT_MAIN, playerA);
        concede(1, PhaseStep.POSTCOMBAT_MAIN, playerD);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertHolder(playerC);
    }

    /** Looking for the next player must not move the turn: D follows A. */
    @Test
    public void test_ActiveHolderLeaves_TheNextTurnIsNotSkipped() {
        giveBoth(playerA);
        concede(1, PhaseStep.POSTCOMBAT_MAIN, playerA);
        setStopAt(2, PhaseStep.PRECOMBAT_MAIN);
        execute();

        assertHolder(playerD);
        Assert.assertEquals("PlayerD", nameOf(currentGame.getActivePlayerId()));
    }

    @Test
    public void test_HolderLeaves_TheActivePlayerGetsBoth() {
        giveBoth(playerC);
        concede(1, PhaseStep.PRECOMBAT_MAIN, playerC);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertHolder(playerA);
    }
}
