package mage.server.draft;

import mage.constants.TournamentPlayerState;
import mage.game.draft.BoosterDraft;
import mage.game.draft.DraftOptions;
import mage.game.result.ResultProtos.TourneyQuitStatus;
import mage.game.tournament.TournamentPlayer;
import mage.players.Player;
import mage.players.PlayerType;
import mage.server.managers.DraftManager;
import mage.server.managers.ManagerFactory;
import mage.server.managers.TableManager;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DraftLifecycleTest {

    @Test
    void staleControllerCannotReplacePlayerAfterDraftEnds() {
        Fixture fixture = new Fixture();
        fixture.draft.fireEndDraftEvent();

        assertFalse(fixture.controller.replacePlayer(fixture.original, fixture.replacement));
        assertSame(fixture.original, fixture.draft.getPlayer(fixture.original.getId()).getPlayer());
        assertNull(fixture.draft.getPlayer(fixture.replacement.getId()));
        assertEquals(0, fixture.draft.boosterStarts.get());
        assertEquals(1, fixture.tableEndCalls.get());
        assertEquals(1, fixture.draftRemovalCalls.get());
    }

    @Test
    void replacementIsRejectedDuringDraftHandoff() throws Exception {
        CountDownLatch handoffEntered = new CountDownLatch(1);
        CountDownLatch releaseHandoff = new CountDownLatch(1);
        Fixture fixture = new Fixture(() -> {
            handoffEntered.countDown();
            try {
                assertTrue(releaseHandoff.await(10, TimeUnit.SECONDS));
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new AssertionError(ex);
            }
        });
        ExecutorService threads = Executors.newFixedThreadPool(2);
        try {
            Future<?> handoff = threads.submit(fixture.draft::fireEndDraftEvent);
            assertTrue(handoffEntered.await(5, TimeUnit.SECONDS));
            Future<Boolean> replacement = threads.submit(
                    () -> fixture.controller.replacePlayer(fixture.original, fixture.replacement));

            assertFalse(replacement.get(5, TimeUnit.SECONDS));
            releaseHandoff.countDown();
            handoff.get(5, TimeUnit.SECONDS);
            assertEquals(0, fixture.draft.boosterStarts.get());
            assertEquals(1, fixture.draftRemovalCalls.get());
        } finally {
            releaseHandoff.countDown();
            threads.shutdownNow();
        }
    }

    @Test
    void unknownUserPickIsIgnored() {
        Fixture fixture = new Fixture();

        assertNull(fixture.controller.sendCardPick(UUID.randomUUID(), UUID.randomUUID(), Collections.emptySet()));
    }

    @Test
    void abortAndSubsequentEndHandOffOnlyOnce() {
        Fixture fixture = new Fixture();

        fixture.controller.abortDraft();
        fixture.draft.fireEndDraftEvent();
        fixture.controller.abortDraft();

        assertTrue(fixture.draft.isAbort());
        assertEquals(1, fixture.tableEndCalls.get());
        assertEquals(1, fixture.draftRemovalCalls.get());
    }

    @Test
    void activeDraftCanReplacePlayerAndResumeBoosterSending() {
        Fixture fixture = new Fixture();

        assertTrue(fixture.controller.replacePlayer(fixture.original, fixture.replacement));
        assertNull(fixture.draft.getPlayer(fixture.original.getId()));
        assertSame(fixture.replacement, fixture.draft.getPlayer(fixture.replacement.getId()).getPlayer());
        assertEquals(1, fixture.draft.boosterStarts.get());
        assertEquals(0, fixture.tableEndCalls.get());
    }

    @Test
    void constructionCannotReopenAQuitSeat() {
        TournamentPlayer seat = new TournamentPlayer(player(), PlayerType.HUMAN);
        seat.setQuit("quit during draft", TourneyQuitStatus.DURING_DRAFTING);

        seat.setConstructing();

        assertEquals(TournamentPlayerState.CANCELED, seat.getState());
        assertTrue(seat.isDoneConstructing());
        assertTrue(seat.hasQuit());
    }

    @Test
    void activeSeatCanStillEnterConstruction() {
        TournamentPlayer seat = new TournamentPlayer(player(), PlayerType.HUMAN);

        seat.setConstructing();

        assertEquals(TournamentPlayerState.CONSTRUCTING, seat.getState());
        assertFalse(seat.isDoneConstructing());
    }

    private static Player player() {
        UUID id = UUID.randomUUID();
        return proxy(Player.class, (unused, method, args) -> {
            switch (method.getName()) {
                case "getId":
                    return id;
                case "isHuman":
                    return true;
                case "getName":
                    return "test seat";
                default:
                    throw new AssertionError(method);
            }
        });
    }

    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler));
    }

    private static class TestDraft extends BoosterDraft {
        private final AtomicInteger boosterStarts = new AtomicInteger();

        TestDraft() {
            super(new DraftOptions(), Collections.emptyList());
        }

        @Override
        public void boosterSendingStart() {
            boosterStarts.incrementAndGet();
        }
    }

    private static class Fixture {
        private final TestDraft draft = new TestDraft();
        private final Player original = player();
        private final Player replacement = player();
        private final UUID tableId = UUID.randomUUID();
        private final AtomicInteger tableEndCalls = new AtomicInteger();
        private final AtomicInteger draftRemovalCalls = new AtomicInteger();
        private final DraftController controller;

        Fixture() {
            this(() -> {});
        }

        Fixture(Runnable onTableEnd) {
            TableManager tableManager = proxy(TableManager.class, (unused, method, args) -> {
                assertEquals("endDraft", method.getName());
                assertEquals(tableId, args[0]);
                assertSame(draft, args[1]);
                tableEndCalls.incrementAndGet();
                onTableEnd.run();
                return null;
            });
            DraftManager draftManager = proxy(DraftManager.class, (unused, method, args) -> {
                assertEquals("removeDraft", method.getName());
                assertEquals(draft.getId(), args[0]);
                draftRemovalCalls.incrementAndGet();
                return null;
            });
            ManagerFactory managers = proxy(ManagerFactory.class, (unused, method, args) -> {
                switch (method.getName()) {
                    case "tableManager":
                        return tableManager;
                    case "draftManager":
                        return draftManager;
                    default:
                        throw new AssertionError(method);
                }
            });
            draft.addPlayer(original);
            draft.setStarted();
            controller = new DraftController(managers, draft, new ConcurrentHashMap<>(), tableId);
        }
    }
}
