package mage.server.draft;

import mage.MageException;
import mage.game.draft.Draft;
import mage.game.draft.DraftPlayer;
import mage.game.draft.DraftPlayerSnapshot;
import mage.game.events.Listener;
import mage.game.events.PlayerQueryEvent;
import mage.game.events.TableEvent;
import mage.players.Player;
import mage.server.User;
import mage.server.managers.ManagerFactory;
import mage.util.ThreadUtils;
import mage.view.DraftPickView;
import org.apache.log4j.Logger;

import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * @author BetaSteward_at_googlemail.com
 */
public class DraftController {

    private static final Logger logger = Logger.getLogger(DraftController.class);

    private final ManagerFactory managerFactory;
    private final ConcurrentMap<UUID, DraftSession> draftSessions = new ConcurrentHashMap<>();
    private final ConcurrentMap<UUID, UUID> userPlayerMap;
    private final UUID draftSessionId;
    private final Draft draft;
    private final UUID tableId;

    // The tournament roster must be committed before the draft can hand off its decks.
    private final Object lifecycleLock = new Object();
    private volatile boolean draftEnded;

    public DraftController(ManagerFactory managerFactory, Draft draft, ConcurrentMap<UUID, UUID> userPlayerMap, UUID tableId) {
        this.managerFactory = managerFactory;
        draftSessionId = UUID.randomUUID();
        this.userPlayerMap = userPlayerMap;
        this.draft = draft;
        this.tableId = tableId;
        init();
    }

    private void init() {
        draft.addTableEventListener(
                (Listener<TableEvent>) event -> {
                    try {
                        switch (event.getEventType()) {
                            case UPDATE:
                                updateDraft();
                                break;
                            case END:
                                endDraft();
                                break;
                        }
                    } catch (MageException ex) {
                        logger.fatal("Table event listener error", ex);
                    }
                }
        );
        draft.addPlayerQueryEventListener(
                (Listener<PlayerQueryEvent>) event -> {
                    try {
                        switch (event.getQueryType()) {
                            case DRAFT_PICK_CARD:
                                pickCard(event.getPlayerId(), event.getMax());
                                break;
                        }
                    } catch (MageException ex) {
                        logger.fatal("Table event listener error", ex);
                    }
                }
        );
        for (DraftPlayer player : draft.getPlayers()) {
            if (!player.getPlayer().isHuman()) {
                player.setJoined();
                logger.debug("player " + player.getPlayer().getId() + " has joined draft " + draft.getId());
            }
        }
    }

    private UUID getPlayerId(UUID userId) {
        return userPlayerMap.get(userId);
    }

    public boolean join(UUID userId) {
        synchronized (lifecycleLock) {
            UUID playerId = getPlayerId(userId);
            DraftPlayer player = playerId == null ? null : draft.getPlayer(playerId);
            if (draftEnded || player == null) {
                return false;
            }
            if (draftSessions.containsKey(playerId)) {
                return true;
            }
            User user = managerFactory.userManager().getUser(userId).orElse(null);
            if (user == null) {
                return false;
            }
            DraftSession draftSession = new DraftSession(managerFactory, draft, userId, playerId);
            draftSessions.put(playerId, draftSession);
            user.addDraft(playerId, draftSession);
            logger.debug("User " + user.getName() + " has joined draft " + draft.getId());
            player.setJoined();
        }
        checkStart();
        return true;
    }

    public Optional<DraftSession> getDraftSession(UUID playerId) {
        return Optional.ofNullable(draftSessions.get(playerId));
    }

    public boolean replacePlayer(Player oldPlayer, Player newPlayer) {
        return replacePlayer(oldPlayer, newPlayer, () -> {});
    }

    public boolean replacePlayer(Player oldPlayer, Player newPlayer, Runnable commitTournamentSeat) {
        DraftSession replacedSession;
        synchronized (lifecycleLock) {
            if (draftEnded || draft.isAbort() || !draft.replacePlayer(oldPlayer, newPlayer)) {
                return false;
            }
            commitTournamentSeat.run();
            replacedSession = draftSessions.remove(oldPlayer.getId());
        }
        if (replacedSession != null) {
            replacedSession.draftOver(); // closes the draft panel of the replaced player
        }
        checkStart();
        return true;
    }

    void checkStart() {
        synchronized (lifecycleLock) {
            if (draftEnded || draft.isAbort() || draft.isStarted() || !allJoined()) {
                return;
            }
            draft.setStarted();
        }
        managerFactory.threadExecutor().getTourneyExecutor().execute(this::startDraft);
    }

    private void startDraft() {
        Thread.currentThread().setName(ThreadUtils.THREAD_PREFIX_TOURNEY_DRAFT + " " + tableId);
        for (final Entry<UUID, DraftSession> entry : draftSessions.entrySet()) {
            synchronized (lifecycleLock) {
                if (draftEnded) {
                    return;
                }
                if (draftSessions.get(entry.getKey()) == entry.getValue() && !entry.getValue().init()) {
                    logger.fatal("Unable to initialize client for playerId " + entry.getKey());
                    //TODO: generate client error message
                    return;
                }
            }
        }
        if (!draftEnded) {
            draft.start();
        }
    }

    private boolean allJoined() {
        if (!draft.allJoined()) {
            return false;
        }
        for (DraftPlayer player : draft.getPlayers()) {
            if (player.getPlayer().isHuman() && !draftSessions.containsKey(player.getPlayer().getId())) {
                return false;
            }
        }
        return true;
    }

    private void endDraft() throws MageException {
        endDraft(null);
    }

    private void endDraft(Runnable abortTournament) throws MageException {
        synchronized (lifecycleLock) {
            if (draftEnded) {
                return;
            }
            if (abortTournament != null) {
                abortTournament.run();
                draft.setAbort(true);
            }
            draftEnded = true;
        }

        // Call the table outside this lock. The replacement path already holds its table lock.
        for (final DraftSession draftSession : draftSessions.values()) {
            draftSession.draftOver();
            draftSession.removeDraft();
        }
        managerFactory.tableManager().endDraft(tableId, draft);
        managerFactory.draftManager().removeDraft(draft.getId());
    }

    public void kill(UUID userId) {
        synchronized (lifecycleLock) {
            if (draftEnded) {
                return;
            }
            UUID playerId = getPlayerId(userId);
            DraftSession session = playerId == null ? null : draftSessions.remove(playerId);
            if (session != null) {
                session.setKilled();
                draft.leave(playerId);
                userPlayerMap.remove(userId, playerId);
            }
        }
    }

    public UUID getSessionId() {
        return this.draftSessionId;
    }

    public DraftPickView sendCardPick(UUID userId, UUID cardId, Set<UUID> hiddenCards) {
        UUID playerId = getPlayerId(userId);
        DraftSession draftSession = playerId == null ? null : draftSessions.get(playerId);
        return draftEnded || draftSession == null ? null : draftSession.sendCardPick(cardId, hiddenCards);
    }

    public void sendCardMark(UUID userId, UUID cardId) {
        draft.setMarkedCard(userPlayerMap.get(userId), cardId);
    }
    
    public void setBoosterLoaded(UUID userId) {
        draft.setBoosterLoaded(userPlayerMap.get(userId));
    }

    private synchronized void updateDraft() throws MageException {
        for (final Entry<UUID, DraftSession> entry : draftSessions.entrySet()) {
            entry.getValue().update();
        }
    }

    private void pickCard(UUID playerId, int timeout) throws MageException {
        // suggestions are needed for disconnected players too (autopick uses it), so prepare it before session check;
        // it can take time, so do it outside the lock
        preparePickSuggests(playerId);
        sendPickCard(playerId, timeout);
    }

    private synchronized void sendPickCard(UUID playerId, int timeout) throws MageException {
        if (draftSessions.containsKey(playerId)) {
            draftSessions.get(playerId).pickCard(timeout);
        }
    }

    private void preparePickSuggests(UUID playerId) {
        // only first send of each pick, re-sends use the same suggestions
        if (!draft.isPickSuggestsNeeded(playerId)) {
            return;
        }
        DraftPlayerSnapshot snapshot = draft.getPlayerSnapshot(playerId);
        if (snapshot == null || !snapshot.isPicking()) {
            return;
        }
        draft.setPickSuggests(playerId, DraftPickSuggesters.makeSuggests(snapshot.getBooster(), snapshot.getPicks()));
    }

    public UUID getTableId() {
        return tableId;
    }

    public void abortDraft() {
        abortDraft(() -> {});
    }

    public void abortDraft(Runnable abortTournament) {
        try {
            endDraft(abortTournament);
        } catch (MageException ex) {
            logger.error("Draft " + draft.getId() + ": can't end the draft on abort", ex);
        }
    }
}
