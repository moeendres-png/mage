package mage.cards.l;

import mage.abilities.common.NegativePowerCombatDamageAbility;
import mage.MageInt;
import mage.abilities.common.ActivateIfConditionActivatedAbility;
import mage.abilities.condition.common.ThresholdCondition;
import mage.abilities.costs.common.SacrificeTargetCost;
import mage.abilities.effects.common.continuous.BoostSourceEffect;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.AbilityWord;
import mage.constants.CardType;
import mage.constants.Duration;
import mage.constants.SubType;
import mage.constants.SuperType;
import mage.filter.common.FilterControlledPermanent;
import mage.filter.predicate.Predicates;
import mage.filter.predicate.mageobject.AnotherPredicate;

import java.util.UUID;

/**
 * @author commander-lab
 */
public final class LootTheAnomaly extends CardImpl {

    private static final FilterControlledPermanent filter = new FilterControlledPermanent("another creature or planeswalker");

    static {
        filter.add(AnotherPredicate.instance);
        filter.add(Predicates.or(
                CardType.CREATURE.getPredicate(),
                CardType.PLANESWALKER.getPredicate()
        ));
    }

    public LootTheAnomaly(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.CREATURE}, "{2}{B}");

        this.supertype.add(SuperType.LEGENDARY);
        this.subtype.add(SubType.BEAST);
        this.subtype.add(SubType.HORROR);
        this.power = new MageInt(-2);
        this.toughness = new MageInt(4);

        // If Loot's power is negative, he assigns combat damage as though his power were positive.
        this.addAbility(new NegativePowerCombatDamageAbility(
                "if {this}'s power is negative, he assigns combat damage as though his power were positive"
        ));

        // Threshold -- Sacrifice another creature or planeswalker: Loot gets -2/-0 until end of turn. Activate only if there are seven or more cards in your graveyard.
        this.addAbility(new ActivateIfConditionActivatedAbility(
                new BoostSourceEffect(-2, 0, Duration.EndOfTurn),
                new SacrificeTargetCost(filter), ThresholdCondition.instance
        ).withConditionText("Activate only if there are seven or more cards in your graveyard").setAbilityWord(AbilityWord.THRESHOLD));
    }

    private LootTheAnomaly(final LootTheAnomaly card) {
        super(card);
    }

    @Override
    public LootTheAnomaly copy() {
        return new LootTheAnomaly(this);
    }
}
