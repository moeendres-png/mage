package mage.cards.m;

import mage.MageInt;
import mage.abilities.common.SourceDealsNoncombatDamageToOpponentTriggeredAbility;
import mage.abilities.condition.common.MyTurnCondition;
import mage.abilities.effects.common.CreateTokenEffect;
import mage.abilities.keyword.ProwessAbility;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.SubType;
import mage.game.permanent.token.RedElementalToken;

import java.util.UUID;

/**
 * @author commander-lab
 */
public final class MoltenLavamancer extends CardImpl {

    public MoltenLavamancer(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.CREATURE}, "{2}{R}");

        this.subtype.add(SubType.ELEMENTAL);
        this.subtype.add(SubType.WARLOCK);
        this.subtype.add(SubType.VILLAIN);
        this.power = new MageInt(2);
        this.toughness = new MageInt(3);

        // Prowess
        this.addAbility(new ProwessAbility());

        // Whenever a source you control deals noncombat damage to one or more of your opponents during your turn, you create a 1/1 red Elemental creature token. This ability triggers only once each turn.
        this.addAbility(new SourceDealsNoncombatDamageToOpponentTriggeredAbility(
                new CreateTokenEffect(new RedElementalToken()).setText("you create a 1/1 red Elemental creature token")
        ).setTriggerPhrase("Whenever a source you control deals noncombat damage to one or more of your opponents during your turn, ")
                .withTriggerCondition(MyTurnCondition.instance)
                .setTriggersLimitEachTurn(1));
    }

    private MoltenLavamancer(final MoltenLavamancer card) {
        super(card);
    }

    @Override
    public MoltenLavamancer copy() {
        return new MoltenLavamancer(this);
    }
}
