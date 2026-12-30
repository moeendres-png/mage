package mage.abilities.keyword;

import mage.abilities.costs.common.ReturnToHandChosenControlledPermanentCost;
import mage.abilities.costs.mana.ManaCost;
import mage.abilities.costs.mana.ManaCosts;
import mage.abilities.costs.mana.ManaCostsImpl;
import mage.cards.Card;
import mage.constants.SpellAbilityCastMode;
import mage.filter.common.FilterControlledCreaturePermanent;
import mage.filter.common.FilterControlledPermanent;
import mage.filter.predicate.Predicates;
import mage.filter.predicate.permanent.CanBeBeamedUpPredicate;
import mage.filter.predicate.permanent.PermanentIdPredicate;
import mage.target.common.TargetControlledPermanent;

import java.util.UUID;

/**
 * Cast from the graveyard for the listed mana cost and return a creature you
 * control to its owner's hand. Exile the spell when it leaves the stack.
 *
 * @author muz
 */
public class BeamMeUpAbility extends CastFromGraveyardAbility {

    private static final FilterControlledPermanent filter = new FilterControlledCreaturePermanent();

    static {
        filter.add(CanBeBeamedUpPredicate.instance);
    }

    private final UUID excludedCreatureId;

    public BeamMeUpAbility(Card card, String manaString) {
        super(card, new ManaCostsImpl<>(manaString), SpellAbilityCastMode.BEAM_ME_UP);
        this.addCost(new ReturnToHandChosenControlledPermanentCost(new TargetControlledPermanent(filter)));
        this.excludedCreatureId = null;
    }

    /**
     * For beam me up granted by a creature which can't be returned to pay the cost
     */
    public BeamMeUpAbility(Card card, ManaCosts<ManaCost> manaCosts, UUID excludedCreatureId) {
        super(card, manaCosts, SpellAbilityCastMode.BEAM_ME_UP);
        FilterControlledPermanent grantedFilter = filter.copy();
        grantedFilter.add(Predicates.not(new PermanentIdPredicate(excludedCreatureId)));
        this.addCost(new ReturnToHandChosenControlledPermanentCost(new TargetControlledPermanent(grantedFilter)));
        this.excludedCreatureId = excludedCreatureId;
    }

    private BeamMeUpAbility(final BeamMeUpAbility ability) {
        super(ability);
        this.excludedCreatureId = ability.excludedCreatureId;
    }

    public UUID getExcludedCreatureId() {
        return excludedCreatureId;
    }

    @Override
    public BeamMeUpAbility copy() {
        return new BeamMeUpAbility(this);
    }

    @Override
    public String getRule() {
        return name + " <i>(You may cast this card from your graveyard for " + getManaCosts().getText()
            + " if you also return a creature you control to its owner's hand. Then exile this spell.)</i>";
    }
}
