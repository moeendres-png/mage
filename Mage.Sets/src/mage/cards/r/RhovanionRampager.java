package mage.cards.r;

import mage.MageInt;
import mage.abilities.Ability;
import mage.abilities.common.AttacksTriggeredAbility;
import mage.abilities.common.DiesSourceTriggeredAbility;
import mage.abilities.costs.common.SacrificeTargetCost;
import mage.abilities.dynamicvalue.common.SourcePermanentPowerValue;
import mage.abilities.effects.OneShotEffect;
import mage.abilities.effects.keyword.AmassEffect;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.Outcome;
import mage.constants.SubType;
import mage.counters.CounterType;
import mage.filter.StaticFilters;
import mage.game.Game;
import mage.game.permanent.Permanent;
import mage.players.Player;

import java.util.UUID;

/**
 * @author commander-lab
 */
public final class RhovanionRampager extends CardImpl {

    public RhovanionRampager(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.CREATURE}, "{2}{B}");

        this.subtype.add(SubType.WOLF);
        this.power = new MageInt(3);
        this.toughness = new MageInt(2);

        // Whenever this creature attacks, you may sacrifice another creature. If you do, put a number of +1/+1 counters on this creature equal to the sacrificed creature's power.
        this.addAbility(new AttacksTriggeredAbility(new RhovanionRampagerEffect()));

        // When this creature dies, amass Goblins X, where X is this creature's power.
        this.addAbility(new DiesSourceTriggeredAbility(
                new AmassEffect(SourcePermanentPowerValue.NOT_NEGATIVE, SubType.GOBLIN, false)
                        .setText("amass Goblins X, where X is this creature's power")
        ));
    }

    private RhovanionRampager(final RhovanionRampager card) {
        super(card);
    }

    @Override
    public RhovanionRampager copy() {
        return new RhovanionRampager(this);
    }
}

class RhovanionRampagerEffect extends OneShotEffect {

    RhovanionRampagerEffect() {
        super(Outcome.BoostCreature);
        staticText = "you may sacrifice another creature. If you do, put a number of +1/+1 counters " +
                "on {this} equal to the sacrificed creature's power";
    }

    private RhovanionRampagerEffect(final RhovanionRampagerEffect o) {
        super(o);
    }

    @Override
    public RhovanionRampagerEffect copy() {
        return new RhovanionRampagerEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        Player player = game.getPlayer(source.getControllerId());
        if (player == null) {
            return false;
        }
        SacrificeTargetCost cost = new SacrificeTargetCost(StaticFilters.FILTER_ANOTHER_CREATURE);
        if (!cost.canPay(source, source, player.getId(), game)
                || !player.chooseUse(outcome, "Sacrifice another creature?", source, game)
                || !cost.pay(source, game, source, player.getId(), true)) {
            return false;
        }
        Permanent permanent = source.getSourcePermanentIfItStillExists(game);
        int power = cost.getPermanents().stream().mapToInt(creature -> creature.getPower().getValue()).sum();
        if (permanent != null && power > 0) {
            permanent.addCounters(CounterType.P1P1.createInstance(power), source, game);
        }
        return true;
    }
}
