package mage.game.tournament;

import mage.cards.Card;
import mage.cards.decks.Deck;
import mage.constants.TournamentPlayerState;
import mage.game.result.ResultProtos.TourneyPlayerProto;
import mage.game.result.ResultProtos.TourneyQuitStatus;
import mage.players.Player;
import mage.players.PlayerType;
import mage.util.DeckBuildUtils;
import mage.util.TournamentUtil;
import org.apache.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * @author BetaSteward_at_googlemail.com
 */
public class TournamentPlayer {

    private static final Logger logger = Logger.getLogger(TournamentPlayer.class);

    protected int points;
    protected PlayerType playerType;
    protected volatile TournamentPlayerState state;
    protected String stateInfo;
    protected String disconnectInfo;
    protected Player player;
    protected volatile Deck deck = null;
    protected String results;
    protected boolean eliminated = false;
    protected volatile boolean quit = false;
    protected volatile boolean doneConstructing;
    protected boolean joined = false;
    protected TourneyQuitStatus quitStatus = TourneyQuitStatus.NO_TOURNEY_QUIT;
    protected TournamentPlayer replacedTournamentPlayer;

    public TournamentPlayer(Player player, PlayerType playerType) {
        this.player = player;
        this.playerType = playerType;
        this.state = TournamentPlayerState.JOINED;
        this.stateInfo = "";
        this.disconnectInfo = "";
        this.results = "";
    }

    public Player getPlayer() {
        return player;
    }

    public PlayerType getPlayerType() {
        return playerType;
    }

    public Deck getDeck() {
        return deck;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public boolean isEliminated() {
        return eliminated;
    }

    public synchronized void setEliminated() {
        if (quit) {
            return;
        }
        this.setDisconnectInfo("");
        this.setState(TournamentPlayerState.ELIMINATED);
        this.eliminated = true;
    }

    public boolean isJoined() {
        return joined;
    }

    public void setJoined() {
        this.joined = true;
    }

    public void setConstructing() {
        beginConstruction();
    }

    // Linearize registration against quit without holding the seat lock across callbacks.
    synchronized boolean beginConstruction() {
        if (quit) {
            return false;
        }
        this.setState(TournamentPlayerState.CONSTRUCTING);
        this.doneConstructing = false;
        return true;
    }

    public synchronized void submitDeck(Deck deck) {
        if (quit) {
            return;
        }
        this.deck = deck; // Check if player manipulated available cards???
        this.setState(TournamentPlayerState.WAITING);
        this.doneConstructing = true;
    }

    public boolean updateDeck(Deck deck, boolean ignoreMainBasicLands) {
        final Deck selected;
        final TournamentPlayerState phase;
        final boolean completed;
        synchronized (this) {
            if (quit || doneConstructing || this.deck == null || deck == null) {
                return false;
            }
            selected = this.deck;
            phase = state;
            completed = doneConstructing;
        }
        // Hashing can invoke card code. Re-check the seat before committing.
        boolean isGood = selected.getDeckHash(ignoreMainBasicLands) == deck.getDeckHash(ignoreMainBasicLands);
        synchronized (this) {
            if (quit || this.deck != selected || state != phase || doneConstructing != completed) {
                return false;
            }
            // Never mutate a possibly shared input on mismatch.
            this.deck = isGood ? deck : new Deck();
        }
        if (!isGood) {
            logger.error("Found cheating tourney player " + player.getName()
                    + " with changed deck, main " + deck.getCards().size() + ", side " + deck.getSideboard().size());
        }
        return isGood;
    }

    /**
     * If user fails to submit deck on time, submit deck as is if meets minimum size,
     * else add basic lands per suggested land counts
     */
    public Deck generateDeck(int minDeckSize) {
        for (;;) {
            final Deck selected;
            synchronized (this) {
                if (quit || doneConstructing || deck == null) {
                    return deck;
                }
                selected = deck;
            }
            // Never hold the seat monitor while looking up cards. An autosave
            // may win meanwhile: prepare the replacement, not the stale deck.
            List<Card> additions = suggestedBasics(selected, minDeckSize);
            synchronized (this) {
                if (quit || doneConstructing) {
                    return deck;
                }
                if (deck != selected) {
                    continue;
                }
                if (!additions.isEmpty()) {
                    selected.getCards().addAll(additions);
                }
                this.setState(TournamentPlayerState.WAITING);
                this.doneConstructing = true;
                return deck;
            }
        }
    }

    protected List<Card> suggestedBasics(Deck selected, int minDeckSize) {
        List<Card> additions = new ArrayList<>();
        Set<Card> main = selected.getMaindeckCards();
        if (main.size() < minDeckSize) {
            int[] lands = DeckBuildUtils.landCountSuggestion(minDeckSize, main);
            Set<String> landSets = TournamentUtil.getLandSetCodeForDeckSets(selected.getExpansionSetCodes());
            String[] basics = {"Plains", "Island", "Swamp", "Mountain", "Forest"};
            for (int i = 0; i < basics.length; i++) {
                additions.addAll(TournamentUtil.getLands(basics[i], lands[i], landSets));
            }
        }
        return additions;
    }

    public boolean isDoneConstructing() {
        return this.doneConstructing;
    }

    public synchronized void setDeck(Deck deck) {
        this.deck = deck;
    }

    public String getResults() {
        return this.results;
    }

    public void setResults(String results) {
        this.results = results;
    }

    public TournamentPlayerState getState() {
        return state;
    }

    public synchronized void setState(TournamentPlayerState state) {
        if (quit) {
            return;
        }
        this.state = state;
    }

    public String getStateInfo() {
        return stateInfo;
    }

    public synchronized void setStateInfo(String stateInfo) {
        if (quit) {
            return;
        }
        this.stateInfo = stateInfo;
    }

    public String getDisconnectInfo() {
        return disconnectInfo;
    }

    public void setDisconnectInfo(String disconnectInfo) {
        this.disconnectInfo = disconnectInfo;
    }

    public boolean hasQuit() {
        return quit;
    }

    public synchronized void setQuit(String info, TourneyQuitStatus status) {
        if (quit) {
            return;
        }
        setEliminated();
        this.setState(TournamentPlayerState.CANCELED);
        this.setStateInfo(info);
        this.quitStatus = status;
        this.doneConstructing = true;
        this.quit = true;
    }

    /**
     * Free resources no longer needed if tournament has ended
     */
    public synchronized void cleanUpOnTournamentEnd() {
        this.deck = null;
    }

    public void setStateAtTournamentEnd() {
        if (this.getState() == TournamentPlayerState.DRAFTING
                || this.getState() == TournamentPlayerState.CONSTRUCTING
                || this.getState() == TournamentPlayerState.DUELING
                || this.getState() == TournamentPlayerState.SIDEBOARDING
                || this.getState() == TournamentPlayerState.WAITING) {
            this.setState(TournamentPlayerState.FINISHED);
        }
    }

    public boolean isInTournament() {
        return !(this.getState() == TournamentPlayerState.CANCELED)
                && !(this.getState() == TournamentPlayerState.ELIMINATED)
                && !(this.getState() == TournamentPlayerState.FINISHED);
    }

    public TournamentPlayer getReplacedTournamentPlayer() {
        return this.replacedTournamentPlayer;
    }

    public void setReplacedTournamentPlayer(TournamentPlayer player) {
        this.replacedTournamentPlayer = player;
    }

    public TourneyPlayerProto toProto() {
        return TourneyPlayerProto.newBuilder()
                .setName(this.player.getName())
                .setPlayerType(this.playerType.toString())
                .setQuit(this.quitStatus)
                .build();
    }
}
