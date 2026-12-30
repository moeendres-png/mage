package mage.cards.s;

import mage.MageObjectReference;
import mage.abilities.Ability;
import mage.abilities.effects.ContinuousEffectImpl;
import mage.abilities.effects.OneShotEffect;
import mage.abilities.effects.ReplacementEffectImpl;
import mage.abilities.token.FoodAbility;
import mage.cards.Card;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.cards.Cards;
import mage.cards.CardsImpl;
import mage.constants.CardType;
import mage.constants.Duration;
import mage.constants.Layer;
import mage.constants.Outcome;
import mage.constants.SubLayer;
import mage.constants.SubType;
import mage.constants.Zone;
import mage.game.Game;
import mage.game.events.GameEvent;
import mage.game.permanent.Permanent;
import mage.players.Player;
import mage.util.CardUtil;
import mage.watchers.common.CardsPutIntoGraveyardWatcher;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * @author commander-lab
 */
public final class SupperForSpiders extends CardImpl {

    public SupperForSpiders(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.INSTANT}, "{1}{B}");

        // Put onto the battlefield under your control all creature cards in your opponents' graveyards that were put there from the battlefield this turn. They are Food artifacts with "{2}, {T}, Sacrifice this artifact: You gain 3 life."
        this.getSpellAbility().addEffect(new SupperForSpidersEffect());
        this.getSpellAbility().addWatcher(new CardsPutIntoGraveyardWatcher());
    }

    private SupperForSpiders(final SupperForSpiders card) {
        super(card);
    }

    @Override
    public SupperForSpiders copy() {
        return new SupperForSpiders(this);
    }
}

class SupperForSpidersEffect extends OneShotEffect {

    SupperForSpidersEffect() {
        super(Outcome.PutCardInPlay);
        staticText = "put onto the battlefield under your control all creature cards in your opponents' graveyards " +
                "that were put there from the battlefield this turn. They are Food artifacts with " +
                "\"{2}, {T}, Sacrifice this artifact: You gain 3 life.\" <i>(They lose all other types and subtypes.)</i>";
    }

    private SupperForSpidersEffect(final SupperForSpidersEffect o) {
        super(o);
    }

    @Override
    public SupperForSpidersEffect copy() {
        return new SupperForSpidersEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        Player controller = game.getPlayer(source.getControllerId());
        CardsPutIntoGraveyardWatcher watcher = game.getState().getWatcher(CardsPutIntoGraveyardWatcher.class);
        if (controller == null || watcher == null) {
            return false;
        }
        Set<UUID> opponents = game.getOpponents(controller.getId());
        Cards cards = new CardsImpl();
        for (Card card : watcher.getCardsPutIntoGraveyardFromBattlefield(game)) {
            if (opponents.contains(card.getOwnerId())
                    && card.isCreature(game)
                    && game.getState().getZone(card.getId()) == Zone.GRAVEYARD) {
                cards.add(card);
            }
        }
        if (cards.isEmpty()) {
            return false;
        }
        // must be added before the move: the cards enter the battlefield as Food artifacts
        List<MageObjectReference> refs = new ArrayList<>();
        for (Card card : cards.getCards(game)) {
            refs.add(new MageObjectReference(card, game, 1));
        }
        game.addEffect(new SupperForSpidersEntersEffect(refs), source);
        game.addEffect(new SupperForSpidersFoodEffect(refs), source);
        return controller.moveCards(cards, Zone.BATTLEFIELD, source, game);
    }

    static void makeFood(Permanent permanent, Game game) {
        permanent.removeAllCardTypes(game);
        permanent.removeAllSubTypes(game);
        permanent.addCardType(game, CardType.ARTIFACT);
        permanent.addSubType(game, SubType.FOOD);
    }
}

/**
 * Layered effects are not applied to a permanent before it's on the battlefield, so other replacement effects
 * (example: creatures enter tapped) need the new types here
 */
class SupperForSpidersEntersEffect extends ReplacementEffectImpl {

    private final List<MageObjectReference> refs;

    SupperForSpidersEntersEffect(List<MageObjectReference> refs) {
        super(Duration.EndOfTurn, Outcome.Neutral, false);
        this.refs = new ArrayList<>(refs);
    }

    private SupperForSpidersEntersEffect(final SupperForSpidersEntersEffect o) {
        super(o);
        this.refs = o.refs;
    }

    @Override
    public SupperForSpidersEntersEffect copy() {
        return new SupperForSpidersEntersEffect(this);
    }

    @Override
    public boolean checksEventType(GameEvent event, Game game) {
        return event.getType() == GameEvent.EventType.ENTERS_THE_BATTLEFIELD_SELF;
    }

    @Override
    public boolean applies(GameEvent event, Ability source, Game game) {
        Permanent permanent = game.getPermanentEntering(event.getTargetId());
        return permanent != null && refs.stream().anyMatch(ref ->
                ref.getSourceId().equals(permanent.getMainCard().getId())
                        && ref.getZoneChangeCounter() == permanent.getZoneChangeCounter(game) + 1); // still the old counter
    }

    @Override
    public boolean replaceEvent(GameEvent event, Ability source, Game game) {
        SupperForSpidersEffect.makeFood(game.getPermanentEntering(event.getTargetId()), game);
        return false;
    }
}

class SupperForSpidersFoodEffect extends ContinuousEffectImpl {

    private final List<MageObjectReference> refs;

    SupperForSpidersFoodEffect(List<MageObjectReference> refs) {
        super(Duration.Custom, Outcome.Neutral);
        this.refs = new ArrayList<>(refs);
    }

    private SupperForSpidersFoodEffect(final SupperForSpidersFoodEffect o) {
        super(o);
        this.refs = o.refs;
    }

    @Override
    public SupperForSpidersFoodEffect copy() {
        return new SupperForSpidersFoodEffect(this);
    }

    @Override
    public boolean apply(Layer layer, SubLayer sublayer, Ability source, Game game) {
        boolean found = false;
        for (MageObjectReference ref : refs) {
            Permanent permanent = CardUtil.getPermanentFromCardPutToBattlefield(game.getCard(ref.getSourceId()), game);
            if (permanent == null || permanent.getZoneChangeCounter(game) != ref.getZoneChangeCounter()) {
                continue;
            }
            found = true;
            switch (layer) {
                case TypeChangingEffects_4:
                    SupperForSpidersEffect.makeFood(permanent, game);
                    break;
                case AbilityAddingRemovingEffects_6:
                    permanent.addAbility(new FoodAbility(), source.getSourceId(), game);
                    break;
            }
        }
        // the cards are not on the battlefield while the effect is just added, so only outdated references remove it
        if (!found && refs.stream().noneMatch(ref ->
                game.getState().getZoneChangeCounter(ref.getSourceId()) <= ref.getZoneChangeCounter())) {
            discard();
        }
        return found;
    }

    @Override
    public boolean apply(Game game, Ability source) {
        return false;
    }

    @Override
    public boolean hasLayer(Layer layer) {
        return layer == Layer.TypeChangingEffects_4 || layer == Layer.AbilityAddingRemovingEffects_6;
    }
}
