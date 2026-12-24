package mage.cards.p;

import mage.abilities.Ability;
import mage.abilities.condition.Condition;
import mage.abilities.condition.common.SourceHasCounterCondition;
import mage.abilities.effects.OneShotEffect;
import mage.abilities.effects.RestrictionEffect;
import mage.abilities.effects.common.WinGameSourceControllerEffect;
import mage.abilities.triggers.BeginningOfCombatTriggeredAbility;
import mage.abilities.triggers.BeginningOfUpkeepTriggeredAbility;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.Duration;
import mage.constants.Outcome;
import mage.constants.TargetController;
import mage.counters.CounterType;
import mage.game.Game;
import mage.game.events.DrawCardEvent;
import mage.game.permanent.Permanent;
import mage.players.Player;

import java.util.UUID;

/**
 * @author xmage-fork
 */
public final class PeaceInOurTime extends CardImpl {

    private static final Condition condition = new SourceHasCounterCondition(CounterType.PEACE, 12);

    public PeaceInOurTime(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.ENCHANTMENT}, "{3}{W}");

        // At the beginning of combat on each player's turn, that player may draw a card.
        // If they do, they can't attack this turn and you put a peace counter on this enchantment.
        this.addAbility(new BeginningOfCombatTriggeredAbility(
                TargetController.EACH_PLAYER, new PeaceInOurTimeEffect(), false
        ));

        // At the beginning of your upkeep, if this enchantment has twelve or more peace counters on it,
        // you win the game.
        this.addAbility(new BeginningOfUpkeepTriggeredAbility(
                new WinGameSourceControllerEffect()
        ).withInterveningIf(condition));
    }

    private PeaceInOurTime(final PeaceInOurTime card) {
        super(card);
    }

    @Override
    public PeaceInOurTime copy() {
        return new PeaceInOurTime(this);
    }
}

class PeaceInOurTimeEffect extends OneShotEffect {

    PeaceInOurTimeEffect() {
        super(Outcome.DrawCard);
        staticText = "that player may draw a card. If they do, they can't attack this turn "
                + "and you put a peace counter on {this}";
    }

    private PeaceInOurTimeEffect(final PeaceInOurTimeEffect effect) {
        super(effect);
    }

    @Override
    public PeaceInOurTimeEffect copy() {
        return new PeaceInOurTimeEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        Player player = game.getPlayer(getTargetPointer().getFirst(game, source));
        if (player == null) {
            return false;
        }
        // 121.3: a player who can't draw cards can't choose to draw
        if (game.getContinuousEffects().preventedByRuleModification(
                new DrawCardEvent(player.getId(), source, null), source, game, true)
                || !player.chooseUse(Outcome.DrawCard,
                "Draw a card? If you do, you can't attack this turn.", source, game)) {
            return true;
        }
        // 118.12: "if they do" checks the choice, not whether the draw was replaced
        player.drawCards(1, source, game);
        game.addEffect(new PeaceInOurTimeRestrictionEffect(player.getId()), source);
        Permanent permanent = source.getSourcePermanentIfItStillExists(game);
        if (permanent != null) {
            permanent.addCounters(CounterType.PEACE.createInstance(), source.getControllerId(), source, game);
        }
        return true;
    }
}

class PeaceInOurTimeRestrictionEffect extends RestrictionEffect {

    private final UUID playerId;

    PeaceInOurTimeRestrictionEffect(UUID playerId) {
        super(Duration.EndOfTurn);
        this.playerId = playerId;
    }

    private PeaceInOurTimeRestrictionEffect(final PeaceInOurTimeRestrictionEffect effect) {
        super(effect);
        this.playerId = effect.playerId;
    }

    @Override
    public PeaceInOurTimeRestrictionEffect copy() {
        return new PeaceInOurTimeRestrictionEffect(this);
    }

    @Override
    public boolean applies(Permanent permanent, Ability source, Game game) {
        // not locked in: creatures the player gets later this turn can't attack either (611.2c)
        return permanent.isControlledBy(playerId);
    }

    @Override
    public boolean canAttack(Game game, boolean canUseChooseDialogs) {
        return false;
    }
}
