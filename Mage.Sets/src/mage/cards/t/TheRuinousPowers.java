package mage.cards.t;

import java.util.*;

import mage.MageIdentifier;
import mage.abilities.Ability;
import mage.abilities.DelayedTriggeredAbility;
import mage.abilities.triggers.BeginningOfUpkeepTriggeredAbility;
import mage.abilities.effects.OneShotEffect;
import mage.abilities.effects.common.LoseLifeTargetEffect;
import mage.cards.*;
import mage.constants.*;
import mage.game.Game;
import mage.game.events.GameEvent;
import mage.game.stack.Spell;
import mage.players.Player;
import mage.target.targetpointer.FixedTarget;
import mage.util.CardUtil;

/**
 *
 * @author jimga150
 */
public final class TheRuinousPowers extends CardImpl {

    public TheRuinousPowers(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.ENCHANTMENT}, "{2}{B}{R}");
        

        // At the beginning of your upkeep, choose an opponent at random. Exile the top card of that player's library.
        // Until end of turn, you may play that card and you may spend mana as though it were mana of any color to cast it.
        // When you cast a spell this way, its owner loses life equal to its mana value.
        Ability ability = new BeginningOfUpkeepTriggeredAbility(new TheRuinousPowersEffect())
                .setIdentifier(MageIdentifier.TheRuinousPowersAlternateCast);
        this.addAbility(ability);
    }

    private TheRuinousPowers(final TheRuinousPowers card) {
        super(card);
    }

    @Override
    public TheRuinousPowers copy() {
        return new TheRuinousPowers(this);
    }
}

// Based on YouFindSomePrisonersEffect
class TheRuinousPowersEffect extends OneShotEffect {

    TheRuinousPowersEffect() {
        super(Outcome.Benefit);
        staticText = "choose an opponent at random. Exile the top card of that player's library. Until end of turn, " +
                "you may play that card and you may spend mana as though it were mana of any color to cast it. " +
                "When you cast a spell this way, its owner loses life equal to its mana value.";
    }

    private TheRuinousPowersEffect(final TheRuinousPowersEffect effect) {
        super(effect);
    }

    @Override
    public TheRuinousPowersEffect copy() {
        return new TheRuinousPowersEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        Player player = game.getPlayer(source.getControllerId());
        if (player == null){
            return false;
        }
        List<UUID> opponents = new ArrayList<>(game.getOpponents(source.getControllerId()));
        if (opponents.isEmpty()) {
            return false;
        }
        Player opponent = game.getPlayer(opponents.get(game.getRulesRandom().nextInt(opponents.size())));
        if (opponent == null) {
            return false;
        }
        Card card = opponent.getLibrary().getFromTop(game);
        player.moveCards(card, Zone.EXILED, source, game);
        if (card != null) {
            CardUtil.makeCardPlayable(game, source, card, false, Duration.EndOfTurn, true);
            game.addDelayedTriggeredAbility(new TheRuinousPowersTriggeredAbility(card.getId()), source);
        }
        return true;
    }
}

// Based on FiresOfMountDoomDelayedTriggeredAbility
class TheRuinousPowersTriggeredAbility extends DelayedTriggeredAbility {

    private final UUID cardId;

    public TheRuinousPowersTriggeredAbility(UUID cardId) {
        super(null, Duration.EndOfTurn);
        this.cardId = cardId;
    }

    private TheRuinousPowersTriggeredAbility(final TheRuinousPowersTriggeredAbility ability) {
        super(ability);
        this.cardId = ability.cardId;
    }

    @Override
    public boolean checkEventType(GameEvent event, Game game) {
        return event.getType() == GameEvent.EventType.SPELL_CAST;
    }

    @Override
    public boolean checkTrigger(GameEvent event, Game game) {
        // a half or the other face has an id of its own
        if (!cardId.equals(CardUtil.getMainCardId(game, event.getSourceId()))){
            return false;
        }
        if (!event.hasApprovingIdentifier(MageIdentifier.TheRuinousPowersAlternateCast)){
            return false;
        }
        Spell spell = game.getStack().getSpell(event.getTargetId());
        if (spell == null){
            return false;
        }
        // the life loss waits on the stack, so the mana value (X included) is taken from the spell now
        this.getEffects().clear();
        this.addEffect(new LoseLifeTargetEffect(spell.getManaValue())
                .setTargetPointer(new FixedTarget(spell.getOwnerId())));
        return true;
    }

    @Override
    public TheRuinousPowersTriggeredAbility copy() {
        return new TheRuinousPowersTriggeredAbility(this);
    }

    @Override
    public String getRule() {
        return "When you cast a spell this way, its owner loses life equal to its mana value.";
    }
}
