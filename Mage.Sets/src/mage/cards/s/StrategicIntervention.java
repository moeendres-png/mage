package mage.cards.s;

import mage.abilities.Ability;
import mage.abilities.common.AttacksAloneControlledTriggeredAbility;
import mage.abilities.effects.common.TapTargetEffect;
import mage.abilities.effects.common.continuous.BoostTargetEffect;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.Duration;
import mage.filter.FilterPermanent;
import mage.filter.common.FilterCreaturePermanent;
import mage.filter.predicate.permanent.ControllerIdPredicate;
import mage.game.Game;
import mage.target.TargetPermanent;
import mage.target.targetadjustment.TargetAdjuster;
import mage.target.targetpointer.FirstTargetPointer;

import java.util.UUID;

/**
 * @author commander-lab
 */
public final class StrategicIntervention extends CardImpl {

    private static final FilterPermanent filter = new FilterCreaturePermanent("creature defending player controls");

    public StrategicIntervention(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.ENCHANTMENT}, "{1}{W}");

        // Whenever a creature you control attacks alone, it gets +1/+1 until end of turn. Tap up to one target creature defending player controls.
        Ability ability = new AttacksAloneControlledTriggeredAbility(
                new BoostTargetEffect(1, 1, Duration.EndOfTurn).setText("it gets +1/+1 until end of turn"), true, false
        );
        ability.addEffect(new TapTargetEffect().setText("Tap up to one target creature defending player controls"));
        ability.addTarget(new TargetPermanent(0, 1, filter));
        ability.setTargetAdjuster(StrategicInterventionAdjuster.instance);
        this.addAbility(ability);
    }

    private StrategicIntervention(final StrategicIntervention card) {
        super(card);
    }

    @Override
    public StrategicIntervention copy() {
        return new StrategicIntervention(this);
    }
}

enum StrategicInterventionAdjuster implements TargetAdjuster {
    instance;

    @Override
    public void adjustTargets(Ability ability, Game game) {
        // the first effect keeps its pointer to the attacker, the second one uses the target
        UUID attackerId = ability.getEffects().get(0).getTargetPointer().getFirst(game, ability);
        ability.getEffects().get(1).setTargetPointer(new FirstTargetPointer());
        ability.getTargets().clear();
        UUID defenderId = attackerId == null ? null : game.getCombat().getDefendingPlayerId(attackerId, game);
        if (defenderId == null) {
            return;
        }
        FilterPermanent filter = new FilterCreaturePermanent("creature defending player controls");
        filter.add(new ControllerIdPredicate(defenderId));
        ability.addTarget(new TargetPermanent(0, 1, filter));
    }
}
