package mage.cards.a;

import mage.MageInt;
import mage.MageObjectReference;
import mage.abilities.Ability;
import mage.abilities.TriggeredAbilityImpl;
import mage.abilities.common.SimpleActivatedAbility;
import mage.abilities.costs.common.TapSourceCost;
import mage.abilities.effects.ContinuousEffect;
import mage.abilities.effects.ContinuousEffectImpl;
import mage.abilities.effects.OneShotEffect;
import mage.abilities.keyword.HasteAbility;
import mage.cards.Card;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.cards.CardsImpl;
import mage.constants.CardType;
import mage.constants.Duration;
import mage.constants.Layer;
import mage.constants.Outcome;
import mage.constants.SubLayer;
import mage.constants.SubType;
import mage.constants.SuperType;
import mage.constants.Zone;
import mage.counters.CounterType;
import mage.filter.StaticFilters;
import mage.game.Game;
import mage.game.events.GameEvent;
import mage.game.permanent.Permanent;
import mage.game.stack.Spell;
import mage.players.Player;
import mage.target.TargetCard;
import mage.target.common.TargetCardInHand;
import mage.target.targetpointer.FixedTarget;
import mage.util.CardUtil;

import java.util.UUID;

/**
 * @author Claude
 */
public final class AlaundoTheSeer extends CardImpl {

    public AlaundoTheSeer(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.CREATURE}, "{2}{G}{U}");

        this.supertype.add(SuperType.LEGENDARY);
        this.subtype.add(SubType.HUMAN, SubType.SHAMAN);
        this.power = new MageInt(3);
        this.toughness = new MageInt(5);


        // {T}: Draw a card, then exile a card from your hand and put a number of time counters on it equal to its mana value. It gains "When the last time counter is removed from this card, if it's exiled, you may cast it without paying its mana cost. If you cast a creature spell this way, it gains haste until end of turn." Then remove a time counter from each other card you own in exile.
        this.addAbility(new SimpleActivatedAbility(new AlaundoTheSeerEffect(), new TapSourceCost()));
    }

    private AlaundoTheSeer(final AlaundoTheSeer card) {
        super(card);
    }

    @Override
    public AlaundoTheSeer copy() {
        return new AlaundoTheSeer(this);
    }
}

class AlaundoTheSeerEffect extends OneShotEffect {

    AlaundoTheSeerEffect() {
        super(Outcome.DrawCard);
        staticText = "draw a card, then exile a card from your hand and put a number of time counters on it equal to " +
                "its mana value. It gains \"When the last time counter is removed from this card, if it's exiled, " +
                "you may cast it without paying its mana cost. If you cast a creature spell this way, it gains haste " +
                "until end of turn.\" Then remove a time counter from each other card you own in exile";
    }

    private AlaundoTheSeerEffect(final AlaundoTheSeerEffect effect) {
        super(effect);
    }

    @Override
    public AlaundoTheSeerEffect copy() {
        return new AlaundoTheSeerEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        Player player = game.getPlayer(source.getControllerId());
        if (player == null) {
            return false;
        }
        player.drawCards(1, source, game);
        Card exiled = null;
        if (!player.getHand().isEmpty()) {
            TargetCard target = new TargetCardInHand();
            player.choose(Outcome.Exile, player.getHand(), target, source, game);
            Card card = game.getCard(target.getFirstTarget());
            if (card != null) {
                player.moveCards(card, Zone.EXILED, source, game);
                if (Zone.EXILED.match(game.getState().getZone(card.getId()))) {
                    exiled = card;
                }
            }
        }
        if (exiled != null) {
            if (exiled.getManaValue() > 0) {
                exiled.addCounters(CounterType.TIME.createInstance(exiled.getManaValue()), source.getControllerId(), source, game);
            }
            game.addEffect(new AlaundoTheSeerGainAbilityEffect(new MageObjectReference(exiled, game)), source);
        }
        for (Card card : game.getExile().getCardsOwned(game, player.getId())) {
            if (exiled == null || !card.getId().equals(exiled.getId())) {
                card.removeCounters(CounterType.TIME.getName(), 1, source, game);
            }
        }
        return true;
    }
}

class AlaundoTheSeerGainAbilityEffect extends ContinuousEffectImpl {

    private final MageObjectReference mor;
    private final Ability ability;

    AlaundoTheSeerGainAbilityEffect(MageObjectReference mor) {
        super(Duration.Custom, Layer.AbilityAddingRemovingEffects_6, SubLayer.NA, Outcome.AddAbility);
        this.mor = mor;
        this.ability = new AlaundoTheSeerTriggeredAbility();
    }

    private AlaundoTheSeerGainAbilityEffect(final AlaundoTheSeerGainAbilityEffect effect) {
        super(effect);
        this.mor = effect.mor;
        this.ability = effect.ability.copy();
    }

    @Override
    public AlaundoTheSeerGainAbilityEffect copy() {
        return new AlaundoTheSeerGainAbilityEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        Card card = mor.getCard(game);
        if (card == null || !Zone.EXILED.match(game.getState().getZone(card.getId()))) {
            discard();
            return false;
        }
        game.getState().addOtherAbility(card, ability);
        return true;
    }
}

class AlaundoTheSeerTriggeredAbility extends TriggeredAbilityImpl {

    AlaundoTheSeerTriggeredAbility() {
        super(Zone.EXILED, new AlaundoTheSeerCastEffect());
    }

    private AlaundoTheSeerTriggeredAbility(final AlaundoTheSeerTriggeredAbility ability) {
        super(ability);
    }

    @Override
    public AlaundoTheSeerTriggeredAbility copy() {
        return new AlaundoTheSeerTriggeredAbility(this);
    }

    @Override
    public boolean checkEventType(GameEvent event, Game game) {
        return event.getType() == GameEvent.EventType.COUNTER_REMOVED;
    }

    @Override
    public boolean checkTrigger(GameEvent event, Game game) {
        if (!CounterType.TIME.getName().equals(event.getData())) {
            return false;
        }
        // counters of a double-faced card are kept and reported by its left half
        Card card = game.getCard(getSourceId());
        return card != null
                && card.getMainCard().getId().equals(CardUtil.getMainCardId(game, event.getTargetId()))
                && card.getCounters(game).getCount(CounterType.TIME) == 0;
    }

    @Override
    public boolean checkInterveningIfClause(Game game) {
        return Zone.EXILED.match(game.getState().getZone(getSourceId()));
    }

    @Override
    public String getRule() {
        return "When the last time counter is removed from this card, if it's exiled, you may cast it without paying " +
                "its mana cost. If you cast a creature spell this way, it gains haste until end of turn.";
    }
}

class AlaundoTheSeerCastEffect extends OneShotEffect {

    AlaundoTheSeerCastEffect() {
        super(Outcome.PlayForFree);
        staticText = "you may cast it without paying its mana cost. " +
                "If you cast a creature spell this way, it gains haste until end of turn";
    }

    private AlaundoTheSeerCastEffect(final AlaundoTheSeerCastEffect effect) {
        super(effect);
    }

    @Override
    public AlaundoTheSeerCastEffect copy() {
        return new AlaundoTheSeerCastEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        Player player = game.getPlayer(source.getControllerId());
        Card card = game.getCard(source.getSourceId());
        if (player == null || card == null || !Zone.EXILED.match(game.getState().getZone(card.getId()))) {
            return false;
        }
        AlaundoTheSeerTracker tracker = new AlaundoTheSeerTracker();
        CardUtil.castSpellWithAttributesForFree(
                player, source, game, new CardsImpl(card.getMainCard()), StaticFilters.FILTER_CARD, tracker
        );
        return true;
    }
}

class AlaundoTheSeerTracker implements CardUtil.SpellCastTracker {

    @Override
    public boolean checkCard(Card card, Game game) {
        return true;
    }

    @Override
    public void addCard(Card card, Ability source, Game game) {
        // a double-faced card is cast as one of its faces, so the spell is found by its main card
        Spell spell = game.getStack()
                .stream()
                .filter(Spell.class::isInstance)
                .map(Spell.class::cast)
                .filter(stackSpell -> !stackSpell.isCopy())
                .filter(stackSpell -> stackSpell.getMainCard().getId().equals(card.getMainCard().getId()))
                .findFirst()
                .orElse(null);
        if (spell != null && spell.isCreature(game)) {
            ContinuousEffect effect = new AlaundoTheSeerHasteEffect();
            // the spell knows which face was cast, and the permanent takes the id of that face
            effect.setTargetPointer(new FixedTarget(spell.getSourceId(), spell.getZoneChangeCounter(game) + 1));
            game.addEffect(effect, source);
        }
    }
}

class AlaundoTheSeerHasteEffect extends ContinuousEffectImpl {

    AlaundoTheSeerHasteEffect() {
        super(Duration.EndOfTurn, Layer.AbilityAddingRemovingEffects_6, SubLayer.NA, Outcome.AddAbility);
    }

    private AlaundoTheSeerHasteEffect(final AlaundoTheSeerHasteEffect effect) {
        super(effect);
    }

    @Override
    public AlaundoTheSeerHasteEffect copy() {
        return new AlaundoTheSeerHasteEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        // the spell becomes the permanent, which is not on the battlefield yet when the effect starts
        Permanent permanent = game.getPermanent(getTargetPointer().getFirst(game, source));
        if (permanent == null) {
            return false;
        }
        permanent.addAbility(HasteAbility.getInstance(), source.getSourceId(), game);
        return true;
    }
}
