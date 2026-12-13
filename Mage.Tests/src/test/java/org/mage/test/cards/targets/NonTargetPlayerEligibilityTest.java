package org.mage.test.cards.targets;

import mage.MageObject;
import mage.abilities.Ability;
import mage.constants.RangeOfInfluence;
import mage.filter.FilterPermanent;
import mage.filter.FilterPlayer;
import mage.filter.common.FilterPermanentOrPlayer;
import mage.filter.predicate.other.PlayerIdPredicate;
import mage.game.Game;
import mage.game.GameState;
import mage.game.permanent.Battlefield;
import mage.players.StubPlayer;
import mage.target.common.TargetPermanentOrPlayer;
import org.junit.Test;

import java.lang.reflect.Proxy;
import java.util.UUID;

import static org.junit.Assert.*;

public class NonTargetPlayerEligibilityTest {
    private static class TestSeat extends StubPlayer {
        TestSeat(String name) {
            super(name, RangeOfInfluence.ONE);
        }

        void include(UUID seat) {
            inRange.add(seat);
        }

        void eliminate() {
            loses = true;
        }

        @Override
        public boolean canBeTargetedBy(MageObject object, UUID controller, Ability source, Game game) {
            return false; // Model protection; the card-level test checks actual hexproof.
        }
    }

    private final TestSeat controller = new TestSeat("controller");
    private final TestSeat candidate = new TestSeat("candidate");
    private final GameState state = new GameState();
    private final Battlefield battlefield = new Battlefield();
    private final Ability source = (Ability) Proxy.newProxyInstance(Ability.class.getClassLoader(),
            new Class<?>[]{Ability.class}, (proxy, method, args) -> {
                if ("getSourceId".equals(method.getName())) {
                    return candidate.getId();
                }
                if ("getControllerId".equals(method.getName())) {
                    return controller.getId();
                }
                throw new AssertionError(method);
            });
    private final Game game = (Game) Proxy.newProxyInstance(Game.class.getClassLoader(),
            new Class<?>[]{Game.class}, (proxy, method, args) -> {
                switch (method.getName()) {
                    case "getState": return state;
                    case "getRangeOfInfluence": return RangeOfInfluence.ONE;
                    case "getPlayer": return state.getPlayers().get(args[0]);
                    case "getObject":
                    case "getPermanent": return null;
                    case "getBattlefield": return battlefield;
                    default: throw new AssertionError(method);
                }
            });

    private void check(boolean eligible) {
        UUID actor = controller.getId();
        UUID seat = candidate.getId();
        state.addPlayer(controller);
        state.addPlayer(candidate);
        controller.include(actor);
        controller.include(seat);
        assertTrue(state.getPlayersInRange(actor, game).contains(seat));
        assertEquals(eligible, candidate.isInGame());
        FilterPlayer players = new FilterPlayer();
        players.add(new PlayerIdPredicate(seat));
        FilterPermanentOrPlayer filter = new FilterPermanentOrPlayer("seat", new FilterPermanent(), players);
        TargetPermanentOrPlayer choice = new TargetPermanentOrPlayer(1, 1, filter, true);
        assertEquals(eligible, choice.canTarget(seat, source, game));
        assertEquals(eligible, choice.canTarget(actor, seat, source, game));
        assertEquals(eligible, choice.canTarget(seat, null, game));
        assertEquals(eligible, choice.canChoose(actor, game));
        assertEquals(eligible, choice.canChoose(actor, source, game));
        assertEquals(eligible, choice.possibleTargets(actor, source, game).contains(seat));
        assertEquals(eligible, choice.possibleTargets(actor, null, game).contains(seat));
        TargetPermanentOrPlayer target = new TargetPermanentOrPlayer(1, 1, filter, false);
        assertFalse(target.canChoose(actor, source, game));
        assertFalse(target.canTarget(seat, source, game));
    }

    @Test
    public void activeAtZeroIsEligibleWithoutTargeting() {
        candidate.initLife(0);
        assertEquals(0, candidate.getLife());
        check(true);
    }

    @Test
    public void eliminatedPlayerIsNotEligible() {
        candidate.initLife(20);
        candidate.eliminate();
        check(false);
    }

    @Test
    public void departedPlayerIsNotEligible() {
        candidate.initLife(20);
        candidate.leave();
        assertTrue(candidate.hasLeft());
        check(false);
    }
}
