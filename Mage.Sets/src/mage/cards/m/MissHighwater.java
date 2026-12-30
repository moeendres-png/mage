package mage.cards.m;

import mage.MageInt;
import mage.abilities.Ability;
import mage.abilities.DelayedTriggeredAbility;
import mage.abilities.common.DealsCombatDamageToAPlayerTriggeredAbility;
import mage.abilities.effects.OneShotEffect;
import mage.abilities.effects.common.CreateTokenCopyTargetEffect;
import mage.abilities.keyword.MenaceAbility;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.Duration;
import mage.constants.Outcome;
import mage.constants.SubType;
import mage.constants.SuperType;
import mage.counters.CounterType;
import mage.game.Game;
import mage.game.events.GameEvent;
import mage.game.permanent.Permanent;
import mage.players.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * @author commander-lab
 */
public final class MissHighwater extends CardImpl {

    public MissHighwater(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.CREATURE}, "{2}{B}{B}");

        this.supertype.add(SuperType.LEGENDARY);
        this.subtype.add(SubType.DEMON);
        this.subtype.add(SubType.ADVISOR);
        this.power = new MageInt(5);
        this.toughness = new MageInt(3);

        // Menace
        this.addAbility(new MenaceAbility(false));

        // Whenever Miss Highwater deals combat damage to a player who doesn't have a contract counter, they may discard their hand. If they do, they draw seven cards and get a contract counter. For as long as they have a contract counter, when they lose the game, for each artifact and creature they controlled, create a token that's a copy of it.
        this.addAbility(new MissHighwaterTriggeredAbility());
    }

    private MissHighwater(final MissHighwater card) {
        super(card);
    }

    @Override
    public MissHighwater copy() {
        return new MissHighwater(this);
    }
}

class MissHighwaterTriggeredAbility extends DealsCombatDamageToAPlayerTriggeredAbility {

    MissHighwaterTriggeredAbility() {
        super(new MissHighwaterContractEffect(), false, true);
        setTriggerPhrase("Whenever {this} deals combat damage to a player who doesn't have a contract counter, ");
    }

    private MissHighwaterTriggeredAbility(final MissHighwaterTriggeredAbility o) {
        super(o);
    }

    @Override
    public MissHighwaterTriggeredAbility copy() {
        return new MissHighwaterTriggeredAbility(this);
    }

    @Override
    public boolean checkTrigger(GameEvent event, Game game) {
        return super.checkTrigger(event, game) && !hasContract(game.getPlayer(event.getTargetId()));
    }

    static boolean hasContract(Player player) {
        return player != null && player.getCountersCount(CounterType.CONTRACT) > 0;
    }
}

class MissHighwaterContractEffect extends OneShotEffect {

    MissHighwaterContractEffect() {
        super(Outcome.DrawCard);
        staticText = "they may discard their hand. If they do, they draw seven cards and get a contract counter. " +
                "For as long as they have a contract counter, when they lose the game, " +
                "for each artifact and creature they controlled, create a token that's a copy of it";
    }

    private MissHighwaterContractEffect(final MissHighwaterContractEffect o) {
        super(o);
    }

    @Override
    public MissHighwaterContractEffect copy() {
        return new MissHighwaterContractEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        Player player = game.getPlayer(getTargetPointer().getFirst(game, source));
        if (player == null || !player.chooseUse(
                outcome, "Discard your hand, draw seven cards and get a contract counter?", source, game
        )) {
            return false;
        }
        player.discard(player.getHand().copy(), false, source, game);
        player.drawCards(7, source, game);
        player.addCounters(CounterType.CONTRACT.createInstance(), source.getControllerId(), source, game);
        if (MissHighwaterTriggeredAbility.hasContract(player)) {
            game.addDelayedTriggeredAbility(new MissHighwaterDelayedTriggeredAbility(player.getId()), source);
        }
        return true;
    }
}

class MissHighwaterDelayedTriggeredAbility extends DelayedTriggeredAbility {

    private final UUID playerId;

    MissHighwaterDelayedTriggeredAbility(UUID playerId) {
        super(new MissHighwaterTokensEffect(), Duration.Custom, true, false);
        this.playerId = playerId;
        setTriggerPhrase("When that player loses the game, ");
    }

    private MissHighwaterDelayedTriggeredAbility(final MissHighwaterDelayedTriggeredAbility o) {
        super(o);
        this.playerId = o.playerId;
    }

    @Override
    public MissHighwaterDelayedTriggeredAbility copy() {
        return new MissHighwaterDelayedTriggeredAbility(this);
    }

    @Override
    public boolean checkEventType(GameEvent event, Game game) {
        return event.getType() == GameEvent.EventType.LOST
                // a conceding player leaves the game before the lost event
                || event.getType() == GameEvent.EventType.LEAVES_GAME;
    }

    @Override
    public boolean checkTrigger(GameEvent event, Game game) {
        if (!playerId.equals(event.getPlayerId())) {
            return false;
        }
        // the permanents leave the game together with the player, so copy them now
        List<Permanent> permanents = new ArrayList<>();
        for (Permanent permanent : game.getBattlefield().getAllActivePermanents(playerId)) {
            if (permanent.isCreature(game) || permanent.isArtifact(game)) {
                permanents.add(permanent.copy());
            }
        }
        getEffects().setValue("lostPermanents", permanents);
        return true;
    }

    @Override
    public boolean isInactive(Game game) {
        return !MissHighwaterTriggeredAbility.hasContract(game.getPlayer(playerId));
    }
}

class MissHighwaterTokensEffect extends OneShotEffect {

    MissHighwaterTokensEffect() {
        super(Outcome.PutCreatureInPlay);
        staticText = "for each artifact and creature they controlled, create a token that's a copy of it";
    }

    private MissHighwaterTokensEffect(final MissHighwaterTokensEffect o) {
        super(o);
    }

    @Override
    public MissHighwaterTokensEffect copy() {
        return new MissHighwaterTokensEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        List<Permanent> permanents = (List<Permanent>) getValue("lostPermanents");
        if (permanents == null) {
            return false;
        }
        for (Permanent permanent : permanents) {
            new CreateTokenCopyTargetEffect().setSavedPermanent(permanent).apply(game, source);
        }
        return true;
    }
}
