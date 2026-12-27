
package mage.cards.p;

import mage.abilities.Ability;
import mage.abilities.common.SimpleActivatedAbility;
import mage.abilities.common.SimpleStaticAbility;
import mage.abilities.costs.common.TapSourceCost;
import mage.abilities.costs.mana.ManaCostsImpl;
import mage.abilities.effects.common.InfoEffect;
import mage.abilities.effects.common.PreventDamageToTargetEffect;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.Duration;
import mage.constants.Zone;
import mage.target.common.TargetAnyTarget;

import java.util.UUID;

/**
 * @author fireshoes
 */
public final class PearlShard extends CardImpl {

    public PearlShard(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.ARTIFACT}, "{3}");

        // {3}, {tap} or {W}, {tap}: Prevent the next 2 damage that would be dealt to any target this turn.
        // two abilities, because only the mana costs of an ability are checked against the available mana
        this.addAbility(new SimpleStaticAbility(Zone.ALL, new InfoEffect("{3}, {T} or {W}, {T}: Prevent the next 2 damage that would be dealt to any target this turn")));
        for (String manaCost : new String[]{"{3}", "{W}"}) {
            Ability ability = new SimpleActivatedAbility(new PreventDamageToTargetEffect(Duration.EndOfTurn, 2), new ManaCostsImpl<>(manaCost));
            ability.addCost(new TapSourceCost());
            ability.addTarget(new TargetAnyTarget());
            this.addAbility(ability.setRuleVisible(false));
        }
    }

    private PearlShard(final PearlShard card) {
        super(card);
    }

    @Override
    public PearlShard copy() {
        return new PearlShard(this);
    }
}
