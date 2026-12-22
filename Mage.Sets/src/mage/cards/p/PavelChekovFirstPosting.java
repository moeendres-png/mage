package mage.cards.p;

import mage.MageInt;
import mage.abilities.Ability;
import mage.abilities.common.SimpleStaticAbility;
import mage.abilities.effects.ReplacementEffectImpl;
import mage.cards.Card;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.cards.Cards;
import mage.cards.CardsImpl;
import mage.constants.CardType;
import mage.constants.Duration;
import mage.constants.Outcome;
import mage.constants.SubType;
import mage.constants.SuperType;
import mage.constants.Zone;
import mage.game.Game;
import mage.game.events.GameEvent;
import mage.players.Player;

import java.util.UUID;

/**
 * @author Claude
 */
public final class PavelChekovFirstPosting extends CardImpl {

    public PavelChekovFirstPosting(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.CREATURE}, "{2}{G}{U}");

        this.supertype.add(SuperType.LEGENDARY);
        this.subtype.add(SubType.HUMAN, SubType.PILOT);
        this.power = new MageInt(1);
        this.toughness = new MageInt(4);


        // If you would draw a card, you may instead choose land or nonland and reveal cards from the top of your library until you reveal a card of the chosen kind. Put that card into your hand and put all other cards revealed this way on the bottom of your library in a random order.
        this.addAbility(new SimpleStaticAbility(new PavelChekovFirstPostingEffect()));
    }

    private PavelChekovFirstPosting(final PavelChekovFirstPosting card) {
        super(card);
    }

    @Override
    public PavelChekovFirstPosting copy() {
        return new PavelChekovFirstPosting(this);
    }
}

class PavelChekovFirstPostingEffect extends ReplacementEffectImpl {

    PavelChekovFirstPostingEffect() {
        super(Duration.WhileOnBattlefield, Outcome.DrawCard);
        staticText = "If you would draw a card, you may instead choose land or nonland and reveal cards " +
                "from the top of your library until you reveal a card of the chosen kind. Put that card into your hand " +
                "and put all other cards revealed this way on the bottom of your library in a random order";
    }

    private PavelChekovFirstPostingEffect(final PavelChekovFirstPostingEffect effect) {
        super(effect);
    }

    @Override
    public PavelChekovFirstPostingEffect copy() {
        return new PavelChekovFirstPostingEffect(this);
    }

    @Override
    public boolean checksEventType(GameEvent event, Game game) {
        return event.getType() == GameEvent.EventType.DRAW_CARD;
    }

    @Override
    public boolean applies(GameEvent event, Ability source, Game game) {
        return source.isControlledBy(event.getPlayerId());
    }

    @Override
    public boolean replaceEvent(GameEvent event, Ability source, Game game) {
        Player player = game.getPlayer(source.getControllerId());
        if (player == null || !player.chooseUse(
                outcome, "Reveal cards until you reveal a land or a nonland card instead of drawing a card?", source, game
        )) {
            return false;
        }
        boolean land = player.chooseUse(
                Outcome.Neutral, "Choose land or nonland", null, "Land", "Nonland", source, game
        );
        game.informPlayers(player.getLogName() + " chooses " + (land ? "land" : "nonland"));
        Cards toReveal = new CardsImpl();
        Card found = null;
        for (Card card : player.getLibrary().getCards(game)) {
            toReveal.add(card);
            if (card.isLand(game) == land) {
                found = card;
                break;
            }
        }
        player.revealCards(source, toReveal, game);
        if (found != null) {
            toReveal.remove(found);
            player.moveCards(found, Zone.HAND, source, game);
        }
        player.putCardsOnBottomOfLibrary(toReveal, game, source, false);
        return true;
    }
}
