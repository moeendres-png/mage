package mage.cards.s;

import mage.abilities.Ability;
import mage.abilities.common.SimpleActivatedAbility;
import mage.abilities.common.SimpleStaticAbility;
import mage.abilities.costs.common.TapSourceCost;
import mage.abilities.costs.mana.ManaCostsImpl;
import mage.abilities.effects.common.InfoEffect;
import mage.abilities.effects.common.ReturnFromGraveyardToHandTargetEffect;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.Zone;
import mage.filter.FilterCard;
import mage.target.common.TargetCardInYourGraveyard;

import java.util.UUID;

/**
 * @author fireshoes
 */
public final class SkeletonShard extends CardImpl {

    private static final FilterCard filter = new FilterCard("artifact creature card from your graveyard");

    static {
        filter.add(CardType.ARTIFACT.getPredicate());
        filter.add(CardType.CREATURE.getPredicate());
    }

    public SkeletonShard(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.ARTIFACT}, "{3}");

        // {3}, {tap} or {B}, {tap}: Return target artifact creature card from your graveyard to your hand.
        // two abilities, because only the mana costs of an ability are checked against the available mana
        this.addAbility(new SimpleStaticAbility(Zone.ALL, new InfoEffect("{3}, {T} or {B}, {T}: Return target artifact creature card from your graveyard to your hand")));
        for (String manaCost : new String[]{"{3}", "{B}"}) {
            Ability ability = new SimpleActivatedAbility(new ReturnFromGraveyardToHandTargetEffect(), new ManaCostsImpl<>(manaCost));
            ability.addCost(new TapSourceCost());
            ability.addTarget(new TargetCardInYourGraveyard(filter));
            this.addAbility(ability.setRuleVisible(false));
        }
    }

    private SkeletonShard(final SkeletonShard card) {
        super(card);
    }

    @Override
    public SkeletonShard copy() {
        return new SkeletonShard(this);
    }
}
