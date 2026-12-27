package org.mage.test.multiplayer;

import mage.abilities.Ability;
import mage.abilities.common.SimpleActivatedAbility;
import mage.abilities.costs.mana.GenericManaCost;
import mage.abilities.effects.ContinuousRuleModifyingEffectImpl;
import mage.abilities.effects.common.InfoEffect;
import mage.constants.Duration;
import mage.constants.MultiplayerAttackOption;
import mage.constants.Outcome;
import mage.constants.PhaseStep;
import mage.constants.RangeOfInfluence;
import mage.constants.Zone;
import mage.game.FreeForAll;
import mage.game.Game;
import mage.game.GameException;
import mage.game.events.GameEvent;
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

    /** CR 726.4: a player who can't become the monarch is passed over, the next one in turn order gets it. */
    @Test
    public void test_ActivePlayerCantBecomeMonarch() {
        addCard(Zone.BATTLEFIELD, playerA, "Mountain");
        addCard(Zone.BATTLEFIELD, playerA, "Forest");
        addCard(Zone.BATTLEFIELD, playerA, "Plains");
        addCard(Zone.HAND, playerA, "Jared Carthalion, True Heir");

        // C becomes the monarch, A can't this turn
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Jared Carthalion, True Heir");
        addTarget(playerA, playerC);
        concede(1, PhaseStep.POSTCOMBAT_MAIN, playerC);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        Assert.assertEquals("PlayerD", nameOf(currentGame.getMonarchId()));
    }

    /** Nobody can take it over: there is no monarch, and a later one draws one card, not two. */
    @Test
    public void test_NobodyCanBecomeMonarch() {
        runCode("monarch", 1, PhaseStep.UPKEEP, playerA, (info, player, game) -> {
            game.setMonarchId(null, playerC.getId());
            Ability source = new SimpleActivatedAbility(new InfoEffect("nobody"), new GenericManaCost(0));
            source.setSourceId(UUID.randomUUID());
            source.setControllerId(playerA.getId());
            game.addEffect(new NoNewMonarchEffect(), source);
        });
        concede(1, PhaseStep.PRECOMBAT_MAIN, playerC);
        runCode("no monarch", 1, PhaseStep.BEGIN_COMBAT, playerA, (info, player, game) ->
                Assert.assertNull(game.getMonarchId()));
        // the effect is over, D (who skips no draw) becomes the monarch in the own turn
        runCode("monarch again", 2, PhaseStep.PRECOMBAT_MAIN, playerD, (info, player, game) ->
                game.setMonarchId(null, playerD.getId()));
        setStopAt(3, PhaseStep.UPKEEP);
        execute();

        Assert.assertEquals("PlayerD", nameOf(currentGame.getMonarchId()));
        assertHandCount(playerD, 2); // turn draw and monarch draw
    }

    private static final class NoNewMonarchEffect extends ContinuousRuleModifyingEffectImpl {

        NoNewMonarchEffect() {
            super(Duration.EndOfTurn, Outcome.Detriment, false, false);
        }

        private NoNewMonarchEffect(final NoNewMonarchEffect effect) {
            super(effect);
        }

        @Override
        public NoNewMonarchEffect copy() {
            return new NoNewMonarchEffect(this);
        }

        @Override
        public boolean checksEventType(GameEvent event, Game game) {
            return event.getType() == GameEvent.EventType.BECOME_MONARCH;
        }

        @Override
        public boolean applies(GameEvent event, Ability source, Game game) {
            return true;
        }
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
