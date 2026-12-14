package mage.server;

import java.lang.reflect.Proxy;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import mage.cards.decks.Deck;
import mage.constants.TournamentPlayerState;
import mage.game.result.ResultProtos.TourneyQuitStatus;
import mage.game.tournament.TournamentImpl;
import mage.game.tournament.TournamentPlayer;
import mage.players.Player;
import org.junit.Test;
import static org.junit.Assert.*;

public class SeatTest {
    private static void quit(TournamentPlayer seat) {
        seat.setQuit("left", TourneyQuitStatus.DURING_DRAFTING);
    }
    private static void canceled(TournamentPlayer seat) {
        assertTrue(seat.hasQuit());
        assertTrue(seat.isDoneConstructing());
        assertEquals(TournamentPlayerState.CANCELED, seat.getState());
    }
    @Test public void preQuitNeverPending() {
        TournamentPlayer seat = new TournamentPlayer(null, null);
        quit(seat);
        seat.setConstructing();
        canceled(seat);
    }
    @Test public void staleSubmissionDoesNotResurrectCanceledSeat() {
        TournamentPlayer seat = new TournamentPlayer(null, null);
        Deck before = new Deck();
        seat.setDeck(before);
        seat.setConstructing();
        quit(seat);
        seat.submitDeck(new Deck());
        canceled(seat);
        assertSame(before, seat.getDeck());
    }
    private static Player player(UUID id, Runnable work) {
        return (Player) Proxy.newProxyInstance(Player.class.getClassLoader(), new Class<?>[]{Player.class},
                (self, m, args) -> {
                    if (m.getName().equals("getId")) return id;
                    if (m.getName().equals("construct")) { work.run(); return null; }
                    throw new AssertionError(m.getName());
                });
    }
    @Test public void quitDoesNotPreventOthersFromFinishing() throws Exception {
        AtomicInteger advanced = new AtomicInteger(), stale = new AtomicInteger(), calls = new AtomicInteger();
        TournamentImpl t = new TournamentImpl(null) {
            @Override protected void runTournament() { throw new AssertionError(); }
            @Override public void nextStep() { advanced.incrementAndGet(); }
        };
        UUID gone = UUID.randomUUID(), healthy = UUID.randomUUID();
        CountDownLatch active = new CountDownLatch(1);
        t.addPlayer(player(gone, () -> { stale.incrementAndGet(); t.submitDeck(gone, new Deck()); }), null);
        t.addPlayer(player(healthy, () -> { calls.incrementAndGet(); active.countDown(); }), null);
        quit(t.getPlayer(gone));
        FutureTask<Void> job = new FutureTask<>(t::construct, null);
        Thread worker = new Thread(job);
        worker.setDaemon(true);
        worker.start();
        try {
            assertTrue(active.await(3, TimeUnit.SECONDS));
            assertFalse(job.isDone());
            t.submitDeck(healthy, new Deck());
            job.get(3, TimeUnit.SECONDS);
            assertEquals(1, calls.get());
            assertEquals(0, stale.get());
            assertEquals(1, advanced.get());
            canceled(t.getPlayer(gone));
            assertEquals(TournamentPlayerState.WAITING, t.getPlayer(healthy).getState());
        } finally {
            quit(t.getPlayer(gone)); quit(t.getPlayer(healthy)); t.quit(gone);
        }
    }

    @Test public void delayedTimerCannotCommitAfterQuit() throws Exception {
        CountDownLatch inLookup = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        TournamentPlayer seat = new TournamentPlayer(null, null);
        seat.setDeck(new Deck() {
            @Override public java.util.Set<mage.cards.Card> getMaindeckCards() {
                inLookup.countDown();
                try {
                    assertTrue(release.await(3, TimeUnit.SECONDS));
                } catch (InterruptedException ex) {
                    throw new AssertionError(ex);
                }
                return super.getMaindeckCards();
            }
        });
        seat.setConstructing();
        FutureTask<Deck> timeout = new FutureTask<>(() -> seat.generateDeck(0));
        new Thread(timeout).start();
        try {
            assertTrue(inLookup.await(3, TimeUnit.SECONDS));
            FutureTask<Void> exit = new FutureTask<>(() -> quit(seat), null);
            new Thread(exit).start();
            exit.get(2, TimeUnit.SECONDS);
        } finally {
            release.countDown();
        }
        assertSame(seat.getDeck(), timeout.get(3, TimeUnit.SECONDS));
        canceled(seat);
    }

    @Test public void ordinaryTimerCompletes() {
        TournamentPlayer seat = new TournamentPlayer(null, null);
        Deck deck = new Deck();
        seat.setDeck(deck);
        seat.setConstructing();
        assertSame(deck, seat.generateDeck(0));
        assertTrue(seat.isDoneConstructing());
        assertEquals(TournamentPlayerState.WAITING, seat.getState());
    }

    @Test public void cleanedUpTimeoutCannotSubmitNullAsCompletedDeck() {
        TournamentImpl t = new TournamentImpl(null) {
            @Override protected void runTournament() { throw new AssertionError(); }
            @Override public void nextStep() { throw new AssertionError(); }
        };
        UUID id = UUID.randomUUID();
        t.addPlayer(player(id, () -> {}), null);
        TournamentPlayer seat = t.getPlayer(id);
        seat.setDeck(new Deck());
        seat.setConstructing();
        seat.cleanUpOnTournamentEnd();
        t.autoSubmit(id, seat.generateDeck(0));
        assertNull(seat.getDeck());
        assertFalse(seat.isDoneConstructing());
        assertEquals(TournamentPlayerState.CONSTRUCTING, seat.getState());
    }

    @Test public void delayedTimeoutNotificationCannotReplaceManualDeckOrUndoCleanup() {
        TournamentImpl t = new TournamentImpl(null) {
            @Override protected void runTournament() { throw new AssertionError(); }
            @Override public void nextStep() { throw new AssertionError(); }
        };
        UUID id = UUID.randomUUID();
        t.addPlayer(player(id, () -> {}), null);
        TournamentPlayer seat = t.getPlayer(id);
        seat.setDeck(new Deck());
        seat.setConstructing();
        Deck prepared = seat.generateDeck(0);
        Deck manual = new Deck();
        t.submitDeck(id, manual);
        t.autoSubmit(id, prepared);
        assertSame(manual, seat.getDeck());
        seat.cleanUpOnTournamentEnd();
        t.autoSubmit(id, prepared);
        assertNull(seat.getDeck());
    }

    @Test public void prebuiltAutoSubmissionStillCompletesAnOpenSeat() {
        TournamentImpl t = new TournamentImpl(null) {
            @Override protected void runTournament() { throw new AssertionError(); }
            @Override public void nextStep() { throw new AssertionError(); }
        };
        UUID id = UUID.randomUUID();
        t.addPlayer(player(id, () -> {}), null);
        TournamentPlayer seat = t.getPlayer(id);
        seat.setConstructing();
        Deck prepared = new Deck();
        t.autoSubmit(id, prepared);
        assertSame(prepared, seat.getDeck());
        assertTrue(seat.isDoneConstructing());
        assertEquals(TournamentPlayerState.WAITING, seat.getState());
    }
}
