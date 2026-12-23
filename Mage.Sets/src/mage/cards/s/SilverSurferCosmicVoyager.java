package mage.cards.s;

import mage.MageInt;
import mage.abilities.Ability;
import mage.abilities.common.EntersBattlefieldTriggeredAbility;
import mage.abilities.common.delayed.AtTheBeginOfNextEndStepDelayedTriggeredAbility;
import mage.abilities.effects.ContinuousEffect;
import mage.abilities.effects.OneShotEffect;
import mage.abilities.effects.ReplacementEffectImpl;
import mage.abilities.effects.common.ReturnToBattlefieldUnderOwnerControlTargetEffect;
import mage.abilities.keyword.FlashAbility;
import mage.abilities.keyword.FlyingAbility;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.Duration;
import mage.constants.Outcome;
import mage.constants.SubType;
import mage.constants.SuperType;
import mage.filter.StaticFilters;
import mage.game.Game;
import mage.game.events.EntersTheBattlefieldEvent;
import mage.game.events.GameEvent;
import mage.game.permanent.Permanent;
import mage.players.Player;
import mage.target.TargetPermanent;
import mage.target.targetpointer.FixedTargets;
import mage.util.CardUtil;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @author Claude
 */
public final class SilverSurferCosmicVoyager extends CardImpl {

    public SilverSurferCosmicVoyager(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.CREATURE}, "{4}{U}{U}");

        this.supertype.add(SuperType.LEGENDARY);
        this.subtype.add(SubType.ALIEN, SubType.HERO);
        this.power = new MageInt(5);
        this.toughness = new MageInt(5);


        // Flash
        this.addAbility(FlashAbility.getInstance());

        // Flying
        this.addAbility(FlyingAbility.getInstance());

        // When Silver Surfer enters, exile any number of other target permanents you control. Return those cards to the battlefield under their owner's control at the beginning of the next end step. If a land enters this way, it enters tapped.
        Ability ability = new EntersBattlefieldTriggeredAbility(new SilverSurferCosmicVoyagerExileEffect());
        ability.addTarget(new TargetPermanent(0, Integer.MAX_VALUE, StaticFilters.FILTER_OTHER_CONTROLLED_PERMANENTS));
        this.addAbility(ability);
    }

    private SilverSurferCosmicVoyager(final SilverSurferCosmicVoyager card) {
        super(card);
    }

    @Override
    public SilverSurferCosmicVoyager copy() {
        return new SilverSurferCosmicVoyager(this);
    }
}

class SilverSurferCosmicVoyagerExileEffect extends OneShotEffect {

    SilverSurferCosmicVoyagerExileEffect() {
        super(Outcome.Neutral);
        staticText = "exile any number of other target permanents you control. Return those cards to the battlefield " +
                "under their owner's control at the beginning of the next end step. If a land enters this way, it enters tapped";
    }

    private SilverSurferCosmicVoyagerExileEffect(final SilverSurferCosmicVoyagerExileEffect effect) {
        super(effect);
    }

    @Override
    public SilverSurferCosmicVoyagerExileEffect copy() {
        return new SilverSurferCosmicVoyagerExileEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        Player player = game.getPlayer(source.getControllerId());
        if (player == null) {
            return false;
        }
        Set<Permanent> toExile = getTargetPointer()
                .getTargets(game, source)
                .stream()
                .map(game::getPermanent)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (toExile.isEmpty()) {
            return false;
        }
        player.moveCardsToExile(
                toExile, source, game, true,
                CardUtil.getExileZoneId(game, source), CardUtil.getSourceName(game, source)
        );
        game.addDelayedTriggeredAbility(new AtTheBeginOfNextEndStepDelayedTriggeredAbility(
                new SilverSurferCosmicVoyagerReturnEffect().setTargetPointer(new FixedTargets(
                        CardUtil.getAllCardsFromPermanentsLeftBattlefield(toExile, game), game
                ))
        ), source);
        return true;
    }
}

class SilverSurferCosmicVoyagerReturnEffect extends OneShotEffect {

    SilverSurferCosmicVoyagerReturnEffect() {
        super(Outcome.PutCardInPlay);
        staticText = "return those cards to the battlefield under their owner's control. " +
                "If a land enters this way, it enters tapped";
    }

    private SilverSurferCosmicVoyagerReturnEffect(final SilverSurferCosmicVoyagerReturnEffect effect) {
        super(effect);
    }

    @Override
    public SilverSurferCosmicVoyagerReturnEffect copy() {
        return new SilverSurferCosmicVoyagerReturnEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        // all cards enter at the same time, only the lands among them enter tapped
        ContinuousEffect tapped = new SilverSurferCosmicVoyagerTappedEffect();
        tapped.setTargetPointer(getTargetPointer().copy());
        game.addEffect(tapped, source);
        return new ReturnToBattlefieldUnderOwnerControlTargetEffect(false, false)
                .setTargetPointer(getTargetPointer().copy())
                .apply(game, source);
    }
}

class SilverSurferCosmicVoyagerTappedEffect extends ReplacementEffectImpl {

    SilverSurferCosmicVoyagerTappedEffect() {
        super(Duration.EndOfTurn, Outcome.Tap);
    }

    private SilverSurferCosmicVoyagerTappedEffect(final SilverSurferCosmicVoyagerTappedEffect effect) {
        super(effect);
    }

    @Override
    public SilverSurferCosmicVoyagerTappedEffect copy() {
        return new SilverSurferCosmicVoyagerTappedEffect(this);
    }

    @Override
    public boolean checksEventType(GameEvent event, Game game) {
        return event.getType() == GameEvent.EventType.ENTERS_THE_BATTLEFIELD;
    }

    @Override
    public boolean applies(GameEvent event, Ability source, Game game) {
        // the fixed targets are bound to the exiled objects, so a later entry of the same card does not match;
        // they hold the main card of a double-faced card, which enters with the id of a half
        Permanent permanent = ((EntersTheBattlefieldEvent) event).getTarget();
        return permanent != null
                && permanent.isLand(game)
                && getTargetPointer().getTargets(game, source).contains(CardUtil.getMainCardId(game, event.getTargetId()));
    }

    @Override
    public boolean replaceEvent(GameEvent event, Ability source, Game game) {
        ((EntersTheBattlefieldEvent) event).getTarget().setTapped(true);
        return false;
    }
}
