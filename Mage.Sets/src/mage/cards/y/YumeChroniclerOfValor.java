package mage.cards.y;

import mage.MageInt;
import mage.abilities.Ability;
import mage.abilities.TriggeredAbilityImpl;
import mage.abilities.common.SimpleStaticAbility;
import mage.abilities.effects.ContinuousEffectImpl;
import mage.abilities.effects.OneShotEffect;
import mage.abilities.keyword.AssistAbility;
import mage.cards.Card;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.CommanderCardType;
import mage.constants.Duration;
import mage.constants.Layer;
import mage.constants.Outcome;
import mage.constants.SubLayer;
import mage.constants.SubType;
import mage.constants.SuperType;
import mage.constants.Zone;
import mage.game.Game;
import mage.game.events.GameEvent;
import mage.game.stack.Spell;
import mage.players.Player;
import mage.target.targetpointer.FixedTarget;
import mage.watchers.common.FirstSpellCastThisTurnWatcher;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

/**
 * @author commander-lab
 */
public final class YumeChroniclerOfValor extends CardImpl {

    public YumeChroniclerOfValor(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.CREATURE}, "{1}{W}");

        this.supertype.add(SuperType.LEGENDARY);
        this.subtype.add(SubType.HUMAN);
        this.subtype.add(SubType.DRUID);
        this.power = new MageInt(1);
        this.toughness = new MageInt(2);

        // The first spell you cast during each of your turns has assist. When you cast that spell, if another player spent mana to cast it, you and that player each draw a card.
        this.addAbility(new SimpleStaticAbility(new YumeChroniclerOfValorEffect()), new FirstSpellCastThisTurnWatcher());
        this.addAbility(new YumeChroniclerOfValorTriggeredAbility());
    }

    private YumeChroniclerOfValor(final YumeChroniclerOfValor card) {
        super(card);
    }

    @Override
    public YumeChroniclerOfValor copy() {
        return new YumeChroniclerOfValor(this);
    }
}

class YumeChroniclerOfValorEffect extends ContinuousEffectImpl {

    private static final Ability assistAbility = new AssistAbility();

    YumeChroniclerOfValorEffect() {
        super(Duration.WhileOnBattlefield, Layer.AbilityAddingRemovingEffects_6, SubLayer.NA, Outcome.AddAbility);
        staticText = "the first spell you cast during each of your turns has assist. " +
                "<i>(As you cast a spell with assist, you may choose another player. " +
                "They may pay some or all of the generic mana in the spell's cost.)</i>";
    }

    private YumeChroniclerOfValorEffect(final YumeChroniclerOfValorEffect o) {
        super(o);
    }

    @Override
    public YumeChroniclerOfValorEffect copy() {
        return new YumeChroniclerOfValorEffect(this);
    }

    /**
     * The first spell of the turn, null if nothing was cast yet
     */
    static UUID getFirstSpellId(Ability source, Game game) {
        FirstSpellCastThisTurnWatcher watcher = game.getState().getWatcher(FirstSpellCastThisTurnWatcher.class);
        return watcher == null ? null : watcher.getIdOfFirstCastSpell(source.getControllerId());
    }

    @Override
    public boolean apply(Game game, Ability source) {
        Player player = game.getPlayer(source.getControllerId());
        if (player == null || !game.isActivePlayer(player.getId())) {
            return false;
        }
        UUID firstSpellId = getFirstSpellId(source, game);
        if (firstSpellId != null) {
            Spell spell = game.getStack().getSpell(firstSpellId);
            if (spell != null) {
                game.getState().addOtherAbility(spell.getCard(), assistAbility);
            }
            return true;
        }
        // no spell yet: the cards need assist too, otherwise the help of other players is unknown before the cast
        Set<Card> cards = new LinkedHashSet<>(player.getHand().getCards(game));
        cards.addAll(player.getGraveyard().getCards(game));
        cards.addAll(game.getExile().getCardsInRange(game, player.getId()));
        cards.addAll(game.getCommanderCardsFromCommandZone(player, CommanderCardType.ANY));
        Card topCard = player.getLibrary().getFromTop(game);
        if (topCard != null) {
            cards.add(topCard);
        }
        for (Card card : cards) {
            if (!card.isLand(game)) {
                game.getState().addOtherAbility(card, assistAbility);
            }
        }
        return true;
    }
}

class YumeChroniclerOfValorTriggeredAbility extends TriggeredAbilityImpl {

    YumeChroniclerOfValorTriggeredAbility() {
        super(Zone.BATTLEFIELD, new YumeChroniclerOfValorDrawEffect());
        setTriggerPhrase("When you cast that spell, if another player spent mana to cast it, ");
    }

    private YumeChroniclerOfValorTriggeredAbility(final YumeChroniclerOfValorTriggeredAbility o) {
        super(o);
    }

    @Override
    public YumeChroniclerOfValorTriggeredAbility copy() {
        return new YumeChroniclerOfValorTriggeredAbility(this);
    }

    @Override
    public boolean checkEventType(GameEvent event, Game game) {
        return event.getType() == GameEvent.EventType.SPELL_CAST;
    }

    @Override
    public boolean checkTrigger(GameEvent event, Game game) {
        if (!isControlledBy(event.getPlayerId())
                || !game.isActivePlayer(getControllerId())
                || !event.getTargetId().equals(YumeChroniclerOfValorEffect.getFirstSpellId(this, game))) {
            return false;
        }
        Spell spell = game.getStack().getSpell(event.getTargetId());
        UUID helperId = spell == null ? null : AssistAbility.getAssistedPlayerId(spell, game);
        if (helperId == null) {
            return false;
        }
        getEffects().setTargetPointer(new FixedTarget(helperId));
        return true;
    }
}

class YumeChroniclerOfValorDrawEffect extends OneShotEffect {

    YumeChroniclerOfValorDrawEffect() {
        super(Outcome.DrawCard);
        staticText = "you and that player each draw a card";
    }

    private YumeChroniclerOfValorDrawEffect(final YumeChroniclerOfValorDrawEffect o) {
        super(o);
    }

    @Override
    public YumeChroniclerOfValorDrawEffect copy() {
        return new YumeChroniclerOfValorDrawEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        Player controller = game.getPlayer(source.getControllerId());
        if (controller != null) {
            controller.drawCards(1, source, game);
        }
        Player helper = game.getPlayer(getTargetPointer().getFirst(game, source));
        if (helper != null) {
            helper.drawCards(1, source, game);
        }
        return true;
    }
}
