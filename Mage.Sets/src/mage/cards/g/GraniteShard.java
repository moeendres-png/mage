package mage.cards.g;

import mage.abilities.Ability;
import mage.abilities.common.SimpleActivatedAbility;
import mage.abilities.common.SimpleStaticAbility;
import mage.abilities.costs.common.TapSourceCost;
import mage.abilities.costs.mana.ManaCostsImpl;
import mage.abilities.effects.common.DamageTargetEffect;
import mage.abilities.effects.common.InfoEffect;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.Zone;
import mage.target.common.TargetAnyTarget;

import java.util.UUID;

/**
 * @author LoneFox
 */
public final class GraniteShard extends CardImpl {

    public GraniteShard(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.ARTIFACT}, "{3}");

        // {3}, {tap} or {R}, {tap}: Granite Shard deals 1 damage to any target.
        // two abilities, because only the mana costs of an ability are checked against the available mana
        this.addAbility(new SimpleStaticAbility(Zone.ALL, new InfoEffect("{3}, {T} or {R}, {T}: {this} deals 1 damage to any target")));
        for (String manaCost : new String[]{"{3}", "{R}"}) {
            Ability ability = new SimpleActivatedAbility(new DamageTargetEffect(1), new ManaCostsImpl<>(manaCost));
            ability.addCost(new TapSourceCost());
            ability.addTarget(new TargetAnyTarget());
            this.addAbility(ability.setRuleVisible(false));
        }
    }

    private GraniteShard(final GraniteShard card) {
        super(card);
    }

    @Override
    public GraniteShard copy() {
        return new GraniteShard(this);
    }
}
