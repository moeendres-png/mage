package mage.server;

import mage.cards.decks.Deck;
import mage.constants.TournamentPlayerState;
import mage.game.result.ResultProtos.TourneyQuitStatus;
import mage.game.tournament.TournamentPlayer;
import org.junit.Test;
import static org.junit.Assert.*;

public class SeatFollowupTest {
    private static TournamentPlayer gone() {
        TournamentPlayer p = new TournamentPlayer(null, null);
        p.setDeck(new Deck());
        p.setConstructing();
        p.setQuit("during construction", TourneyQuitStatus.DURING_CONSTRUCTION);
        return p;
    }
    @Test public void delayedTimeoutMustNotSetWaiting() {
        TournamentPlayer p = gone();
        p.submitDeck(p.generateDeck(0));
        assertEquals(TournamentPlayerState.CANCELED, p.getState());
    }
    @Test public void delayedConstructCallbackMustNotUndoCancel() {
        TournamentPlayer p = gone();
        p.setState(TournamentPlayerState.CONSTRUCTING);
        assertEquals(TournamentPlayerState.CANCELED, p.getState());
    }
    @Test public void delayedMissingDeckTimeoutPreservesQuitMetadata() {
        TournamentPlayer p = gone();
        p.setDeck(null);
        p.setEliminated();
        p.setStateInfo("No deck for auto submit");
        assertEquals(TournamentPlayerState.CANCELED, p.getState());
        assertEquals("during construction", p.getStateInfo());
    }

    private static Deck forest() {
        Deck d = new Deck();
        d.getCards().add(new mage.cards.basiclands.Forest(java.util.UUID.randomUUID(),
                new mage.cards.CardSetInfo("Forest", "M10", "246", mage.constants.Rarity.LAND)));
        return d;
    }

    @Test public void nonemptyAutosaveWorksUntilQuit() {
        TournamentPlayer p = new TournamentPlayer(null, null);
        p.setDeck(forest());
        p.setConstructing();
        Deck saved = forest();
        assertTrue(p.updateDeck(saved, false));
        assertSame(saved, p.getDeck());
        p.setQuit("left", TourneyQuitStatus.DURING_CONSTRUCTION);
        assertFalse(p.updateDeck(forest(), false));
        assertSame(saved, p.getDeck());
        assertEquals(1, saved.getCards().size());
    }

    @Test public void quitDuringHashDoesNotBlockOrAcceptAutosave() throws Exception {
        TournamentPlayer p = new TournamentPlayer(null, null);
        Deck saved = new Deck();
        p.setDeck(saved);
        p.setConstructing();
        java.util.concurrent.CountDownLatch started = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CountDownLatch proceed = new java.util.concurrent.CountDownLatch(1);
        Deck incoming = new Deck() {
            @Override public long getDeckHash(boolean ignore) {
                started.countDown();
                try {
                    assertTrue(proceed.await(5, java.util.concurrent.TimeUnit.SECONDS));
                } catch (InterruptedException ex) {
                    throw new AssertionError(ex);
                }
                return super.getDeckHash(ignore);
            }
        };
        java.util.concurrent.FutureTask<Boolean> save = new java.util.concurrent.FutureTask<>(
                () -> p.updateDeck(incoming, false));
        new Thread(save).start();
        try {
            assertTrue(started.await(3, java.util.concurrent.TimeUnit.SECONDS));
            java.util.concurrent.FutureTask<Void> exit = new java.util.concurrent.FutureTask<>(
                    () -> p.setQuit("left", TourneyQuitStatus.DURING_CONSTRUCTION), null);
            new Thread(exit).start();
            exit.get(2, java.util.concurrent.TimeUnit.SECONDS);
        } finally {
            proceed.countDown();
        }
        assertFalse(save.get(3, java.util.concurrent.TimeUnit.SECONDS));
        assertSame(saved, p.getDeck());
    }

    @Test public void activeChangedPoolStillFailsClosed() {
        mage.players.Player player = (mage.players.Player) java.lang.reflect.Proxy.newProxyInstance(
                mage.players.Player.class.getClassLoader(), new Class<?>[]{mage.players.Player.class},
                (self, method, args) -> "probe");
        TournamentPlayer p = new TournamentPlayer(player, null);
        p.setDeck(new Deck());
        p.setConstructing();
        Deck incoming = forest();
        assertFalse(p.updateDeck(incoming, false));
        assertTrue(p.getDeck().getCards().isEmpty());
        assertTrue(p.getDeck().getSideboard().isEmpty());
        assertEquals(1, incoming.getCards().size());
    }

    @Test public void delayedEndOrDraftCallbackCannotReviveQuitSeat() {
        TournamentPlayer p = gone();
        p.setState(TournamentPlayerState.DRAFTING);
        assertFalse(p.isInTournament());
        p.setState(TournamentPlayerState.FINISHED);
        assertEquals(TournamentPlayerState.CANCELED, p.getState());
        assertEquals("during construction", p.getStateInfo());
    }

    @Test public void timeoutAfterTournamentCleanupDoesNotDereferenceMissingDeck() {
        TournamentPlayer p = new TournamentPlayer(null, null);
        p.setDeck(new Deck());
        p.setConstructing();
        p.cleanUpOnTournamentEnd();
        assertNull(p.generateDeck(0));
        assertNull(p.getDeck());
        assertFalse(p.isDoneConstructing());
    }

    @Test public void timeoutChecksAutosavedPoolBeforeCompleting() throws Exception {
        TournamentPlayer seat = new TournamentPlayer(null, null);
        java.util.concurrent.CountDownLatch lookup = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CountDownLatch release = new java.util.concurrent.CountDownLatch(1);
        Deck original = new Deck() {
            @Override public java.util.Set<mage.cards.Card> getMaindeckCards() {
                lookup.countDown();
                try {
                    assertTrue(release.await(5, java.util.concurrent.TimeUnit.SECONDS));
                } catch (InterruptedException interrupted) {
                    throw new AssertionError(interrupted);
                }
                return super.getMaindeckCards();
            }
        };
        original.getCards().addAll(forest().getCards());
        seat.setDeck(original);
        seat.setConstructing();
        java.util.concurrent.atomic.AtomicBoolean checked = new java.util.concurrent.atomic.AtomicBoolean();
        Deck replacement = new Deck() {
            @Override public java.util.Set<mage.cards.Card> getMaindeckCards() {
                checked.set(true);
                return super.getMaindeckCards();
            }
        };
        replacement.getCards().addAll(forest().getCards());
        java.util.concurrent.FutureTask<Deck> timeout = new java.util.concurrent.FutureTask<>(
                () -> seat.generateDeck(1));
        new Thread(timeout).start();
        try {
            assertTrue(lookup.await(3, java.util.concurrent.TimeUnit.SECONDS));
            assertTrue(seat.updateDeck(replacement, false));
        } finally {
            release.countDown();
        }
        assertSame(replacement, timeout.get(3, java.util.concurrent.TimeUnit.SECONDS));
        assertTrue(checked.get());
        assertTrue(seat.isDoneConstructing());
        assertFalse(seat.updateDeck(original, false));
        assertSame(replacement, seat.getDeck());
    }

    @Test public void onlyReplacementGetsItsMissingBasicDuringTimeoutRetry() {
        Deck original = forest();
        Deck replacement = forest();
        java.util.concurrent.atomic.AtomicInteger lookups = new java.util.concurrent.atomic.AtomicInteger();
        TournamentPlayer seat = new TournamentPlayer(null, null) {
            @Override protected java.util.List<mage.cards.Card> suggestedBasics(Deck selected, int min) {
                assertEquals(2, min);
                assertEquals(1, selected.getMaindeckCards().size());
                if (lookups.incrementAndGet() == 1) {
                    assertSame(original, selected);
                    assertTrue(updateDeck(replacement, false));
                } else {
                    assertSame(replacement, selected);
                }
                return new java.util.ArrayList<>(forest().getCards());
            }
        };
        seat.setDeck(original);
        seat.setConstructing();
        assertSame(replacement, seat.generateDeck(2));
        assertEquals(2, lookups.get());
        assertEquals(1, original.getMaindeckCards().size());
        assertEquals(2, replacement.getMaindeckCards().size());
        assertTrue(seat.isDoneConstructing());
    }
}
