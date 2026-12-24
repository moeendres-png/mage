package mage.cards.e;

import mage.abilities.Ability;
import mage.abilities.effects.OneShotEffect;
import mage.cards.Card;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.cards.Cards;
import mage.cards.CardsImpl;
import mage.constants.CardType;
import mage.constants.Outcome;
import mage.constants.Zone;
import mage.filter.FilterCard;
import mage.game.Game;
import mage.players.Player;
import mage.target.TargetCard;
import mage.target.common.TargetOpponent;
import mage.util.CardUtil;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * In the Commander game types the sideboard is not reachable: every card in it except a companion
 * becomes a commander when the game starts. So there the spell normally finds nothing.
 *
 * @author xmage-fork
 */
public final class ExtrapolateTheImpossible extends CardImpl {

    public ExtrapolateTheImpossible(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.SORCERY}, "{1}{B}");

        // You may reveal exactly two cards you own with different names from outside the game.
        // An opponent chooses one of them. You put that card into your hand.
        this.getSpellAbility().addEffect(new ExtrapolateTheImpossibleEffect());
    }

    private ExtrapolateTheImpossible(final ExtrapolateTheImpossible card) {
        super(card);
    }

    @Override
    public ExtrapolateTheImpossible copy() {
        return new ExtrapolateTheImpossible(this);
    }
}

class ExtrapolateTheImpossibleEffect extends OneShotEffect {

    ExtrapolateTheImpossibleEffect() {
        super(Outcome.DrawCard);
        staticText = "you may reveal exactly two cards you own with different names from outside the game. "
                + "An opponent chooses one of them. You put that card into your hand";
    }

    private ExtrapolateTheImpossibleEffect(final ExtrapolateTheImpossibleEffect effect) {
        super(effect);
    }

    @Override
    public ExtrapolateTheImpossibleEffect copy() {
        return new ExtrapolateTheImpossibleEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        Player controller = game.getPlayer(source.getControllerId());
        if (controller == null) {
            return false;
        }
        Cards sideboard = controller.getSideboard();
        Set<Card> owned = sideboard.getCards(game);
        boolean differentNames = owned.stream().anyMatch(
                first -> owned.stream().anyMatch(second -> first != second && !CardUtil.haveSameNames(first, second))
        );
        if (!differentNames
                || !controller.chooseUse(outcome, "Reveal two cards with different names from outside the game?", source, game)) {
            return true;
        }
        TargetCard target = new ExtrapolateTheImpossibleTarget();
        target.withNotTarget(true);
        controller.choose(outcome, sideboard, target, source, game);
        Cards revealed = new CardsImpl(target.getTargets());
        if (revealed.size() != 2) {
            return true;
        }
        controller.revealCards(source, revealed, game);

        TargetOpponent targetOpponent = new TargetOpponent(true);
        controller.choose(Outcome.Benefit, targetOpponent, source, game);
        Player opponent = game.getPlayer(targetOpponent.getFirstTarget());
        if (opponent == null) {
            return false;
        }
        TargetCard choice = new TargetCard(Zone.ALL, new FilterCard("card to put into " + controller.getName() + "'s hand"));
        choice.withNotTarget(true);
        opponent.choose(Outcome.Detriment, revealed, choice, source, game);
        Card card = game.getCard(choice.getFirstTarget());
        return card != null && controller.moveCards(card, Zone.HAND, source, game);
    }
}

class ExtrapolateTheImpossibleTarget extends TargetCard {

    ExtrapolateTheImpossibleTarget() {
        super(2, 2, Zone.ALL, new FilterCard("cards with different names from outside the game"));
    }

    private ExtrapolateTheImpossibleTarget(final ExtrapolateTheImpossibleTarget target) {
        super(target);
    }

    @Override
    public ExtrapolateTheImpossibleTarget copy() {
        return new ExtrapolateTheImpossibleTarget(this);
    }

    private boolean hasNewName(UUID cardId, Game game) {
        Card card = game.getCard(cardId);
        return this.getTargets()
                .stream()
                .filter(chosen -> !chosen.equals(cardId))
                .noneMatch(chosen -> CardUtil.haveSameNames(card, game.getCard(chosen)));
    }

    @Override
    public boolean canTarget(UUID playerId, UUID id, Ability source, Game game) {
        return super.canTarget(playerId, id, source, game) && hasNewName(id, game);
    }

    @Override
    public Set<UUID> possibleTargets(UUID sourceControllerId, Ability source, Game game) {
        return super.possibleTargets(sourceControllerId, source, game)
                .stream()
                .filter(id -> hasNewName(id, game))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
