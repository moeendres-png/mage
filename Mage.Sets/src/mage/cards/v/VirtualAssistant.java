package mage.cards.v;

import mage.MageInt;
import mage.abilities.common.SpellCastControllerTriggeredAbility;
import mage.abilities.condition.common.TeamworkCondition;
import mage.abilities.effects.common.CreateTokenEffect;
import mage.abilities.keyword.DefenderAbility;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.SubType;
import mage.filter.FilterSpell;
import mage.filter.predicate.Predicate;
import mage.game.Game;
import mage.game.permanent.token.Robot11HeroToken;
import mage.game.stack.Spell;
import mage.game.stack.StackObject;

import java.util.UUID;

/**
 * @author commander-lab
 */
public final class VirtualAssistant extends CardImpl {

    private static final FilterSpell filter = new FilterSpell("a spell using teamwork");

    static {
        filter.add(VirtualAssistantPredicate.instance);
    }

    public VirtualAssistant(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.ARTIFACT, CardType.CREATURE}, "{1}{U}");

        this.subtype.add(SubType.ILLUSION);
        this.subtype.add(SubType.ADVISOR);
        this.power = new MageInt(3);
        this.toughness = new MageInt(3);

        // Defender
        this.addAbility(DefenderAbility.getInstance());

        // Whenever you cast a spell using teamwork, create a 1/1 colorless Robot Hero artifact creature token with flying.
        this.addAbility(new SpellCastControllerTriggeredAbility(new CreateTokenEffect(new Robot11HeroToken()), filter, false));
    }

    private VirtualAssistant(final VirtualAssistant card) {
        super(card);
    }

    @Override
    public VirtualAssistant copy() {
        return new VirtualAssistant(this);
    }
}

enum VirtualAssistantPredicate implements Predicate<StackObject> {
    instance;

    @Override
    public boolean apply(StackObject input, Game game) {
        return input instanceof Spell && TeamworkCondition.instance.apply(game, ((Spell) input).getSpellAbility());
    }

    @Override
    public String toString() {
        return "using teamwork";
    }
}
