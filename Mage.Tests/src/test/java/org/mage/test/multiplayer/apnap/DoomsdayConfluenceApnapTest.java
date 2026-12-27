package org.mage.test.multiplayer.apnap;

import mage.abilities.Ability;
import mage.constants.MultiplayerAttackOption;
import mage.constants.Outcome;
import mage.constants.PhaseStep;
import mage.constants.RangeOfInfluence;
import mage.constants.Zone;
import mage.game.FreeForAll;
import mage.game.Game;
import mage.game.GameException;
import mage.game.mulligan.MulliganType;
import mage.players.Player;
import mage.target.Target;
import org.junit.Assert;
import org.junit.Test;
import org.mage.test.player.TestComputerPlayer;
import org.mage.test.player.TestPlayer;
import org.mage.test.serverside.base.impl.CardTestPlayerAPIImpl;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * CR 101.4: the players choose in APNAP order, then the actions happen simultaneously. While the players
 * choose for a mode of Doomsday Confluence, nothing has been sacrificed or discarded for that mode.
 */
public class DoomsdayConfluenceApnapTest extends CardTestPlayerAPIImpl {

    private static final String CONFLUENCE = "Doomsday Confluence";

    /**
     * "name of the chooser: number of cards in all graveyards"
     */
    private final List<String> asked = new ArrayList<>();

    @Override
    protected Game createNewGameAndPlayers() throws GameException, FileNotFoundException {
        Game game = new FreeForAll(MultiplayerAttackOption.MULTIPLE, RangeOfInfluence.ALL,
                MulliganType.GAME_DEFAULT.getMulligan(0), 20, 7);
        playerA = createPlayer(game, "PlayerA");
        playerB = createPlayer(game, "PlayerB");
        playerC = createPlayer(game, "PlayerC");
        return game;
    }

    @Override
    protected TestPlayer createNewPlayer(String playerName, RangeOfInfluence rangeOfInfluence) {
        return new RecordingPlayer(new TestComputerPlayer(playerName, rangeOfInfluence), asked);
    }

    private void cast(String mode) {
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 3);
        addCard(Zone.HAND, playerA, CONFLUENCE);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, CONFLUENCE);
        setChoice(playerA, "X=1");
        setChoice(playerA, mode);
    }

    @Test
    public void test_SacrificeTogether() {
        cast("Each player sacrifices a nonartifact creature of their choice");
        for (TestPlayer player : Arrays.asList(playerA, playerB, playerC)) {
            addCard(Zone.BATTLEFIELD, player, "Grizzly Bears");
            addCard(Zone.BATTLEFIELD, player, "Hill Giant");
            setChoice(player, "Hill Giant");
        }
        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        Assert.assertEquals(Arrays.asList("PlayerA: 0", "PlayerC: 0", "PlayerB: 0"), asked);
        for (TestPlayer player : Arrays.asList(playerA, playerB, playerC)) {
            assertGraveyardCount(player, "Hill Giant", 1);
            assertPermanentCount(player, "Grizzly Bears", 1);
        }
    }

    @Test
    public void test_DiscardTogether() {
        for (TestPlayer player : Arrays.asList(playerB, playerC)) {
            addCard(Zone.HAND, player, "Grizzly Bears");
            addCard(Zone.HAND, player, "Hill Giant");
        }
        cast("Each opponent discards a card");
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        Assert.assertEquals(Arrays.asList("PlayerC: 0", "PlayerB: 0"), asked);
        assertHandCount(playerB, 1);
        assertHandCount(playerC, 1);
    }

    /**
     * Turn order A -> C -> B. APNAP order starts with the active player, not with the caster.
     */
    @Test
    public void test_DiscardInAnOpponentsTurn() {
        for (TestPlayer player : Arrays.asList(playerB, playerC)) {
            addCard(Zone.HAND, player, "Grizzly Bears");
            addCard(Zone.HAND, player, "Hill Giant");
        }
        addCard(Zone.BATTLEFIELD, playerA, "Leyline of Anticipation");
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 3);
        addCard(Zone.HAND, playerA, CONFLUENCE);
        castSpell(3, PhaseStep.PRECOMBAT_MAIN, playerA, CONFLUENCE); // PlayerB's turn
        setChoice(playerA, "X=1");
        setChoice(playerA, "Each opponent discards a card");
        setStopAt(3, PhaseStep.BEGIN_COMBAT);
        execute();

        Assert.assertEquals(Arrays.asList("PlayerB: 0", "PlayerC: 0"), asked);
    }

    static final class RecordingPlayer extends TestPlayer {

        private final List<String> asked;

        private RecordingPlayer(TestComputerPlayer computerPlayer, List<String> asked) {
            super(computerPlayer);
            this.asked = asked;
        }

        private RecordingPlayer(final RecordingPlayer player) {
            super(player);
            this.asked = player.asked;
        }

        @Override
        public RecordingPlayer copy() {
            return new RecordingPlayer(this);
        }

        private void record(Game game, Ability source) {
            if (source != null && source.getSourceObject(game) != null
                    && CONFLUENCE.equals(source.getSourceObject(game).getName())) {
                int cards = 0;
                for (Player player : game.getPlayers().values()) {
                    cards += player.getGraveyard().size();
                }
                asked.add(getName() + ": " + cards);
            }
        }

        @Override
        public boolean choose(Outcome outcome, Target target, Ability source, Game game) {
            record(game, source);
            return super.choose(outcome, target, source, game);
        }

        @Override
        public boolean chooseTarget(Outcome outcome, Target target, Ability source, Game game) {
            record(game, source);
            return super.chooseTarget(outcome, target, source, game);
        }
    }
}
