package mage.server.draft;

import mage.cards.CardSetInfo;
import mage.cards.basiclands.Island;
import mage.cards.decks.Deck;
import mage.constants.Rarity;
import mage.constants.TournamentPlayerState;
import mage.game.draft.BoosterDraft;
import mage.game.draft.DraftOptions;
import mage.game.draft.DraftPlayer;
import mage.game.events.TableEvent;
import mage.game.result.ResultProtos.TourneyQuitStatus;
import mage.game.tournament.TournamentImpl;
import mage.game.tournament.TournamentPlayer;
import mage.interfaces.callback.ClientCallback;
import mage.interfaces.callback.ClientCallbackMethod;
import mage.players.Player;
import mage.players.PlayerType;
import mage.server.User;
import mage.server.managers.DraftManager;
import mage.server.managers.ManagerFactory;
import mage.server.managers.TableManager;
import mage.server.managers.UserManager;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertAll;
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
    void botReplacesUnjoinedSeatWithoutSchedulingBeforeStart() {
        TestDraft draft = new TestDraft();
        Player human = player();
        Player bot = player(false);
        draft.addPlayer(human);

        assertTrue(draft.replacePlayer(human, bot));

        assertAll(
                () -> assertTrue(draft.getPlayer(bot.getId()).isJoined()),
                () -> assertTrue(draft.allJoined()),
                () -> assertFalse(draft.isStarted()),
                () -> assertEquals(0, draft.boosterStarts.get())
        );
    }

    @Test
    void delayedJoinOfReplacedUserIsIgnored() {
        Fixture fixture = new Fixture();
        assertTrue(fixture.controller.replacePlayer(fixture.original, fixture.replacement));

        assertFalse(fixture.controller.join(fixture.originalUserId));

        assertFalse(fixture.controller.getDraftSession(fixture.original.getId()).isPresent());
        assertSame(fixture.replacement, fixture.draft.getPlayer(fixture.replacement.getId()).getPlayer());
    }

    @Test
    void delayedJoinOfRemovedDraftClosesTheClientPanel() {
        UUID draftId = UUID.randomUUID();
        AtomicReference<ClientCallback> notification = new AtomicReference<>();
        User user = new User(null, "test seat", "localhost", null) {
            @Override
            public void fireCallback(ClientCallback callback) {
                notification.set(callback);
            }
        };
        UserManager users = proxy(UserManager.class, (unused, method, args) -> {
            assertEquals("getUser", method.getName());
            assertEquals(user.getId(), args[0]);
            return Optional.of(user);
        });
        ManagerFactory managers = proxy(ManagerFactory.class, (unused, method, args) -> {
            assertEquals("userManager", method.getName());
            return users;
        });

        new DraftManagerImpl(managers).joinDraft(draftId, user.getId());

        assertEquals(ClientCallbackMethod.DRAFT_OVER, notification.get().getMethod());
        assertEquals(draftId, notification.get().getObjectId());
    }

    @Test
    void abortedDraftNotifiesConstructionWithoutEnteringCompetition() {
        AtomicInteger notices = new AtomicInteger();
        AtomicInteger steps = new AtomicInteger();
        TournamentImpl tournament = new TournamentImpl(null) {
            @Override
            public void nextStep() {
                steps.incrementAndGet();
            }

            @Override
            protected void runTournament() {
                throw new AssertionError("An aborted draft cannot enter competition");
            }
        };
        tournament.addTableEventListener(event -> {
            assertEquals(TableEvent.EventType.CONSTRUCT, event.getEventType());
            notices.incrementAndGet();
        });
        tournament.setAbort(true);

        tournament.construct();

        assertEquals(1, notices.get());
        assertEquals(0, steps.get());
    }

    @Test
    void engineAbortRejectsAnOpenPickAndDoesNotStartBoosterSender() {
        DraftWithRealSender draft = new DraftWithRealSender();
        Player human = player();
        Island island = new Island(human.getId(), new CardSetInfo("Island", "M21", "263", Rarity.LAND));
        draft.addPlayer(human);
        draft.setStarted();
        DraftPlayer seat = draft.getPlayer(human.getId());
        seat.setBoosterAndLoad(new ArrayList<>(Collections.singletonList(island)));
        seat.setPickingAndSending();

        draft.setAbort(true);
        try {
            draft.boosterSendingStart();

            assertAll(
                    () -> assertFalse(draft.hasBoosterSender()),
                    () -> assertNull(draft.addPick(human.getId(), island.getId(), Collections.emptySet())),
                    () -> assertTrue(seat.getDeck().getSideboard().isEmpty()),
                    () -> assertEquals(Collections.singletonList(island), seat.getBooster())
            );
        } finally {
            draft.boosterSendingEndDraft();
        }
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

    @Test
    void lateDeckSubmissionCannotReopenAQuitSeat() {
        TournamentPlayer seat = new TournamentPlayer(player(), PlayerType.HUMAN);
        Deck original = new Deck();
        seat.setDeck(original);
        seat.setQuit("quit during construction", TourneyQuitStatus.DURING_CONSTRUCTION);

        seat.submitDeck(new Deck());

        assertEquals(TournamentPlayerState.CANCELED, seat.getState());
        assertSame(original, seat.getDeck());
        assertTrue(seat.isDoneConstructing());
    }

    private static Player player() {
        return player(true);
    }

    private static Player player(boolean human) {
        UUID id = UUID.randomUUID();
        return proxy(Player.class, (unused, method, args) -> {
            switch (method.getName()) {
                case "getId":
                    return id;
                case "isHuman":
                    return human;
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

    private static class DraftWithRealSender extends BoosterDraft {
        DraftWithRealSender() {
            super(new DraftOptions(), Collections.emptyList());
        }

        boolean hasBoosterSender() {
            return boosterSendingExecutor != null;
        }

        @Override
        protected void boosterSendingEndDraft() {
            super.boosterSendingEndDraft();
        }
    }

    private static class Fixture {
        private final TestDraft draft = new TestDraft();
        private final Player original = player();
        private final Player replacement = player();
        private final UUID originalUserId = UUID.randomUUID();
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
            controller = new DraftController(managers, draft,
                    new ConcurrentHashMap<>(Collections.singletonMap(originalUserId, original.getId())), tableId);
        }
    }
}
