package mage.cards.p;

import mage.abilities.Ability;
import mage.abilities.common.AttacksCreatureYouControlTriggeredAbility;
import mage.abilities.common.SimpleStaticAbility;
import mage.abilities.condition.common.RaidCondition;
import mage.abilities.effects.AsThoughEffectImpl;
import mage.abilities.effects.OneShotEffect;
import mage.cards.Card;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.AsThoughEffectType;
import mage.constants.CardType;
import mage.constants.Duration;
import mage.constants.Outcome;
import mage.filter.FilterPermanent;
import mage.filter.common.FilterControlledCreaturePermanent;
import mage.filter.predicate.permanent.EnteredThisTurnPredicate;
import mage.game.Game;
import mage.players.Player;
import mage.util.CardUtil;
import mage.watchers.common.PlayerAttackedWatcher;

import java.util.Collections;
import java.util.UUID;

/**
 * @author commander-lab
 */
public final class PickUpThePace extends CardImpl {

    private static final FilterPermanent filter = new FilterControlledCreaturePermanent("creature you control that entered this turn");

    static {
        filter.add(EnteredThisTurnPredicate.instance);
    }

    public PickUpThePace(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.ENCHANTMENT}, "{1}{R}");

        // Whenever a creature you control that entered this turn attacks, exile the top card of your library.
        this.addAbility(new AttacksCreatureYouControlTriggeredAbility(new PickUpThePaceExileEffect(), false, filter));

        // You may play cards exiled with this enchantment as long as you attacked this turn.
        this.addAbility(new SimpleStaticAbility(new PickUpThePacePlayEffect()), new PlayerAttackedWatcher());
    }

    private PickUpThePace(final PickUpThePace card) {
        super(card);
    }

    @Override
    public PickUpThePace copy() {
        return new PickUpThePace(this);
    }
}

class PickUpThePaceExileEffect extends OneShotEffect {

    PickUpThePaceExileEffect() {
        super(Outcome.Benefit);
        staticText = "exile the top card of your library";
    }

    private PickUpThePaceExileEffect(final PickUpThePaceExileEffect o) {
        super(o);
    }

    @Override
    public PickUpThePaceExileEffect copy() {
        return new PickUpThePaceExileEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        Player player = game.getPlayer(source.getControllerId());
        Card card = player == null ? null : player.getLibrary().getFromTop(game);
        if (card == null) {
            return false;
        }
        player.moveCardsToExile(
                card, source, game, true,
                CardUtil.getExileZoneId(game, source), CardUtil.getSourceName(game, source)
        );
        CardUtil.rememberExiledWithSource(game, source, Collections.singleton(card));
        return true;
    }
}

class PickUpThePacePlayEffect extends AsThoughEffectImpl {

    PickUpThePacePlayEffect() {
        super(AsThoughEffectType.PLAY_FROM_NOT_OWN_HAND_ZONE, Duration.WhileOnBattlefield, Outcome.Benefit);
        staticText = "you may play cards exiled with {this} as long as you attacked this turn";
    }

    private PickUpThePacePlayEffect(final PickUpThePacePlayEffect o) {
        super(o);
    }

    @Override
    public PickUpThePacePlayEffect copy() {
        return new PickUpThePacePlayEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        return true;
    }

    @Override
    public boolean applies(UUID objectId, Ability source, UUID affectedControllerId, Game game) {
        return source.isControlledBy(affectedControllerId)
                && RaidCondition.instance.apply(game, source)
                && CardUtil.isExiledWithSource(game, source, objectId, false);
    }
}
