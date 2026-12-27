package mage.cards.h;

import mage.abilities.Ability;
import mage.abilities.common.SimpleActivatedAbility;
import mage.abilities.common.SimpleStaticAbility;
import mage.abilities.costs.common.TapSourceCost;
import mage.abilities.costs.mana.ManaCostsImpl;
import mage.abilities.effects.common.InfoEffect;
import mage.abilities.effects.common.continuous.GainAbilityTargetEffect;
import mage.abilities.keyword.TrampleAbility;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.Duration;
import mage.constants.Zone;
import mage.target.common.TargetCreaturePermanent;

import java.util.UUID;

/**
 * @author LoneFox
 */
public final class HeartwoodShard extends CardImpl {

    public HeartwoodShard(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.ARTIFACT}, "{3}");

        // {3}, {tap} or {G}, {tap}: Target creature gains trample until end of turn.
        // two abilities, because only the mana costs of an ability are checked against the available mana
        this.addAbility(new SimpleStaticAbility(Zone.ALL, new InfoEffect("{3}, {T} or {G}, {T}: Target creature gains trample until end of turn")));
        for (String manaCost : new String[]{"{3}", "{G}"}) {
            Ability ability = new SimpleActivatedAbility(new GainAbilityTargetEffect(TrampleAbility.getInstance(), Duration.EndOfTurn), new ManaCostsImpl<>(manaCost));
            ability.addCost(new TapSourceCost());
            ability.addTarget(new TargetCreaturePermanent());
            this.addAbility(ability.setRuleVisible(false));
        }
    }

    private HeartwoodShard(final HeartwoodShard card) {
        super(card);
    }

    @Override
    public HeartwoodShard copy() {
        return new HeartwoodShard(this);
    }
}
