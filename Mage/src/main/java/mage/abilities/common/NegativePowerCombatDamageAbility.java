package mage.abilities.common;

import mage.abilities.StaticAbility;
import mage.abilities.effects.common.InfoEffect;
import mage.constants.Zone;

/**
 * If the power is negative, the creature assigns combat damage as though its power were positive.
 * The power itself is not changed. Implemented in CombatGroup.
 *
 * @author commander-lab
 */
public class NegativePowerCombatDamageAbility extends StaticAbility {

    public NegativePowerCombatDamageAbility() {
        this("if {this}'s power is negative, it assigns combat damage as though its power were positive");
    }

    public NegativePowerCombatDamageAbility(String rule) {
        super(Zone.BATTLEFIELD, new InfoEffect(rule));
    }

    private NegativePowerCombatDamageAbility(final NegativePowerCombatDamageAbility ability) {
        super(ability);
    }

    @Override
    public NegativePowerCombatDamageAbility copy() {
        return new NegativePowerCombatDamageAbility(this);
    }
}
