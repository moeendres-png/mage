package org.mage.test.cards.single.msc;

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
import mage.target.Target;
import mage.target.common.TargetDefender;
import org.junit.Assert;
import org.junit.Test;
import org.mage.test.player.TestComputerPlayer;
import org.mage.test.player.TestPlayer;
import org.mage.test.serverside.base.impl.CardTestPlayerAPIImpl;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Insatiable Hunger in a four-player game: "Galactus attacks an opponent with the most life
 * among your opponents each combat if able". No attack command is given in these tests, so
 * every attack below is forced by the requirement (Combat.checkAttackRequirements with
 * RequirementEffect.mustAttackDefenders).
 *
 * @author commander-lab
 */
public class GalactusDevourerOfWorldsMultiplayerTest extends CardTestPlayerAPIImpl {

    private static final String GALACTUS = "Galactus, Devourer of Worlds";

    /** Defender names offered at each forced-attack choice; shared with the copies of the player. */
    private final List<Set<String>> offeredDefenders = new ArrayList<>();

    @Override
    protected TestPlayer createNewPlayer(String playerName, RangeOfInfluence rangeOfInfluence) {
        return new RecordingPlayer(new TestComputerPlayer(playerName, rangeOfInfluence), offeredDefenders);
    }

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

    @Test
    public void testAttacksTheOpponentWithTheMostLife() {
        setStrictChooseMode(true);
        addCard(Zone.BATTLEFIELD, playerA, GALACTUS);
        setLife(playerB, 15);
        setLife(playerC, 25);
        setLife(playerD, 10);

        setStopAt(1, PhaseStep.END_TURN);
        execute();

        // fails if the requirement is missing (no attack) or picks another defender
        assertLife(playerC, 25 - 12);
        assertLife(playerB, 15);
        assertLife(playerD, 10);
    }

    @Test
    public void testTieForMostLifeLetsTheControllerChooseAmongTheTied() {
        setStrictChooseMode(true);
        addCard(Zone.BATTLEFIELD, playerA, GALACTUS);
        setLife(playerB, 25);
        setLife(playerC, 25);
        setLife(playerD, 10);

        // two defenders satisfy the requirement: the controller chooses one of them
        addTarget(playerA, playerB);

        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertLife(playerB, 25 - 12);
        assertLife(playerC, 25);
        assertLife(playerD, 10);
    }

    @Test
    public void testNoRequirementWithSilverSurfer() {
        setStrictChooseMode(true);
        addCard(Zone.BATTLEFIELD, playerA, GALACTUS);
        addCard(Zone.BATTLEFIELD, playerA, "Silver Surfer, Galactus's Herald");
        setLife(playerC, 25);

        setStopAt(1, PhaseStep.END_TURN);
        execute();

        // control: without Silver Surfer the first test shows Galactus is able to attack here
        assertLife(playerB, 20);
        assertLife(playerC, 25);
        assertLife(playerD, 20);
    }

    @Test
    public void testLowerLifeOpponentIsNotAChoice() {
        // same tie as above: PlayerD (10 life) is not among the defenders Galactus must attack.
        // Without the requirement for the tied defenders every opponent would be offered.
        setStrictChooseMode(true);
        addCard(Zone.BATTLEFIELD, playerA, GALACTUS);
        setLife(playerB, 25);
        setLife(playerC, 25);
        setLife(playerD, 10);

        addTarget(playerA, playerB);

        setStopAt(1, PhaseStep.END_TURN);
        execute();

        Assert.assertEquals("one forced-attack choice between the tied opponents",
                Collections.singletonList(new HashSet<>(Arrays.asList("PlayerB", "PlayerC"))), offeredDefenders);
    }

    /** Test player that records which defenders a forced attack offers. */
    static final class RecordingPlayer extends TestPlayer {

        private final List<Set<String>> offered;

        private RecordingPlayer(TestComputerPlayer computerPlayer, List<Set<String>> offered) {
            super(computerPlayer);
            this.offered = offered;
        }

        private RecordingPlayer(final RecordingPlayer player) {
            super(player);
            this.offered = player.offered;
        }

        @Override
        public RecordingPlayer copy() {
            return new RecordingPlayer(this);
        }

        @Override
        public boolean chooseTarget(Outcome outcome, Target target, Ability source, Game game) {
            if (target instanceof TargetDefender) {
                offered.add(target.possibleTargets(getId(), source, game).stream()
                        .map(id -> game.getPlayer(id) == null ? id.toString() : game.getPlayer(id).getName())
                        .collect(Collectors.toSet()));
            }
            return super.chooseTarget(outcome, target, source, game);
        }
    }
}
