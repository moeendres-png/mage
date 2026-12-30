package mage.cards.n;

import mage.MageInt;
import mage.abilities.Ability;
import mage.abilities.common.EntersBattlefieldTriggeredAbility;
import mage.abilities.common.SimpleStaticAbility;
import mage.abilities.condition.common.CastFromEverywhereSourceCondition;
import mage.abilities.condition.common.ThresholdCondition;
import mage.abilities.effects.AsThoughEffectImpl;
import mage.abilities.effects.AsThoughManaEffect;
import mage.abilities.effects.OneShotEffect;
import mage.cards.Card;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.AbilityWord;
import mage.constants.AsThoughEffectType;
import mage.constants.CardType;
import mage.constants.Duration;
import mage.constants.ManaType;
import mage.constants.Outcome;
import mage.constants.SubType;
import mage.constants.Zone;
import mage.filter.StaticFilters;
import mage.game.Game;
import mage.players.ManaPoolItem;
import mage.players.Player;
import mage.target.TargetCard;
import mage.target.common.TargetOpponent;
import mage.util.CardUtil;

import java.util.Collections;
import java.util.UUID;

/**
 * @author commander-lab
 */
public final class NullSummoner extends CardImpl {

    public NullSummoner(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.CREATURE}, "{2}{U}{B}");

        this.subtype.add(SubType.HUMAN);
        this.subtype.add(SubType.WARLOCK);
        this.power = new MageInt(4);
        this.toughness = new MageInt(2);

        // When this creature enters, if you cast it, target opponent reveals their hand. You choose a nonland card from it. Exile that card.
        Ability ability = new EntersBattlefieldTriggeredAbility(new NullSummonerExileEffect())
                .withInterveningIf(CastFromEverywhereSourceCondition.instance);
        ability.addTarget(new TargetOpponent());
        this.addAbility(ability);

        // Threshold -- As long as there are seven or more cards in your graveyard, you may cast the exiled card, and mana of any type can be spent to cast that spell.
        ability = new SimpleStaticAbility(new NullSummonerCastEffect());
        ability.addEffect(new NullSummonerManaEffect());
        this.addAbility(ability.setAbilityWord(AbilityWord.THRESHOLD));
    }

    private NullSummoner(final NullSummoner card) {
        super(card);
    }

    @Override
    public NullSummoner copy() {
        return new NullSummoner(this);
    }
}

class NullSummonerExileEffect extends OneShotEffect {

    NullSummonerExileEffect() {
        super(Outcome.Exile);
        staticText = "target opponent reveals their hand. You choose a nonland card from it. Exile that card";
    }

    private NullSummonerExileEffect(final NullSummonerExileEffect o) {
        super(o);
    }

    @Override
    public NullSummonerExileEffect copy() {
        return new NullSummonerExileEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        Player controller = game.getPlayer(source.getControllerId());
        Player opponent = game.getPlayer(getTargetPointer().getFirst(game, source));
        if (controller == null || opponent == null) {
            return false;
        }
        opponent.revealCards(source, opponent.getHand(), game);
        if (opponent.getHand().count(StaticFilters.FILTER_CARD_NON_LAND, game) == 0) {
            return true;
        }
        TargetCard target = new TargetCard(Zone.HAND, StaticFilters.FILTER_CARD_A_NON_LAND);
        target.withNotTarget(true);
        controller.choose(outcome, opponent.getHand(), target, source, game);
        Card card = opponent.getHand().get(target.getFirstTarget(), game);
        if (card == null) {
            return true;
        }
        controller.moveCardsToExile(
                card, source, game, true,
                CardUtil.getExileZoneId(game, source), CardUtil.getSourceName(game, source)
        );
        CardUtil.rememberExiledWithSource(game, source, Collections.singleton(card));
        return true;
    }
}

class NullSummonerCastEffect extends AsThoughEffectImpl {

    NullSummonerCastEffect() {
        super(AsThoughEffectType.CAST_FROM_NOT_OWN_HAND_ZONE, Duration.WhileOnBattlefield, Outcome.PlayForFree);
        staticText = "as long as there are seven or more cards in your graveyard, you may cast the exiled card";
    }

    private NullSummonerCastEffect(final NullSummonerCastEffect o) {
        super(o);
    }

    @Override
    public NullSummonerCastEffect copy() {
        return new NullSummonerCastEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        return true;
    }

    @Override
    public boolean applies(UUID objectId, Ability source, UUID affectedControllerId, Game game) {
        return source.isControlledBy(affectedControllerId)
                && ThresholdCondition.instance.apply(game, source)
                && CardUtil.isExiledWithSource(game, source, objectId, false);
    }
}

class NullSummonerManaEffect extends AsThoughEffectImpl implements AsThoughManaEffect {

    NullSummonerManaEffect() {
        super(AsThoughEffectType.SPEND_OTHER_MANA, Duration.WhileOnBattlefield, Outcome.Benefit);
        staticText = ", and mana of any type can be spent to cast that spell";
    }

    private NullSummonerManaEffect(final NullSummonerManaEffect o) {
        super(o);
    }

    @Override
    public NullSummonerManaEffect copy() {
        return new NullSummonerManaEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        return true;
    }

    @Override
    public boolean applies(UUID objectId, Ability source, UUID affectedControllerId, Game game) {
        return source.isControlledBy(affectedControllerId)
                && ThresholdCondition.instance.apply(game, source)
                && CardUtil.isExiledWithSource(game, source, objectId, true);
    }

    @Override
    public ManaType getAsThoughManaType(ManaType manaType, ManaPoolItem mana, UUID affectedControllerId, Ability source, Game game) {
        return mana.getFirstAvailable();
    }
}
