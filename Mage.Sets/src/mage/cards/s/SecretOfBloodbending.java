package mage.cards.s;

import mage.abilities.Ability;
import mage.abilities.condition.common.WaterbendedCondition;
import mage.abilities.effects.OneShotEffect;
import mage.abilities.effects.common.ExileSpellEffect;
import mage.abilities.keyword.WaterbendAbility;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.Outcome;
import mage.constants.SubType;
import mage.constants.TurnPhase;
import mage.game.Game;
import mage.game.turn.TurnMod;
import mage.players.Player;
import mage.target.common.TargetOpponent;

import java.util.UUID;

/**
 * @author commander-lab
 */
public final class SecretOfBloodbending extends CardImpl {

    public SecretOfBloodbending(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.SORCERY}, "{U}{U}{U}{U}");

        this.subtype.add(SubType.LESSON);

        // As an additional cost to cast this spell, you may waterbend {10}.
        this.addAbility(new WaterbendAbility(10));

        // You control target opponent during their next combat phase. If this spell's additional cost was paid, you control that player during their next turn instead.
        this.getSpellAbility().addEffect(new SecretOfBloodbendingEffect());
        this.getSpellAbility().addTarget(new TargetOpponent());

        // Exile Secret of Bloodbending.
        this.getSpellAbility().addEffect(new ExileSpellEffect().concatBy("<br>"));
    }

    private SecretOfBloodbending(final SecretOfBloodbending card) {
        super(card);
    }

    @Override
    public SecretOfBloodbending copy() {
        return new SecretOfBloodbending(this);
    }
}

class SecretOfBloodbendingEffect extends OneShotEffect {

    SecretOfBloodbendingEffect() {
        super(Outcome.Benefit);
        staticText = "you control target opponent during their next combat phase. " +
                "If this spell's additional cost was paid, you control that player during their next turn instead. " +
                "<i>(You see all cards that player could see and make all decisions for them.)</i>";
    }

    private SecretOfBloodbendingEffect(final SecretOfBloodbendingEffect o) {
        super(o);
    }

    @Override
    public SecretOfBloodbendingEffect copy() {
        return new SecretOfBloodbendingEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        Player opponent = game.getPlayer(getTargetPointer().getFirst(game, source));
        if (opponent == null) {
            return false;
        }
        TurnMod turnMod = new TurnMod(opponent.getId());
        if (WaterbendedCondition.instance.apply(game, source)) {
            turnMod.withNewController(source.getControllerId());
        } else {
            turnMod.withNewPhaseController(source.getControllerId(), TurnPhase.COMBAT);
        }
        game.getState().getTurnMods().add(turnMod);
        return true;
    }
}
