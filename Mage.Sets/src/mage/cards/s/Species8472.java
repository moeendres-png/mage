package mage.cards.s;

import mage.MageInt;
import mage.MageObject;
import mage.abilities.Ability;
import mage.abilities.common.EntersBattlefieldTriggeredAbility;
import mage.abilities.common.SimpleStaticAbility;
import mage.abilities.dynamicvalue.DynamicValue;
import mage.abilities.dynamicvalue.common.DifferentlyNamedPermanentCount;
import mage.abilities.effects.ContinuousRuleModifyingEffectImpl;
import mage.abilities.effects.common.GainLifeEffect;
import mage.abilities.effects.common.combat.CantBeBlockedByCreaturesSourceEffect;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.Duration;
import mage.constants.Outcome;
import mage.constants.SubType;
import mage.filter.StaticFilters;
import mage.filter.common.FilterCreaturePermanent;
import mage.game.Game;
import mage.game.command.CommandObject;
import mage.game.events.GameEvent;
import mage.game.permanent.Permanent;
import mage.game.stack.StackAbility;
import mage.game.stack.StackObject;

import java.util.UUID;

/**
 * @author commander-lab
 */
public final class Species8472 extends CardImpl {

    private static final DynamicValue xValue = new DifferentlyNamedPermanentCount(StaticFilters.FILTER_CONTROLLED_PERMANENT_LANDS);
    private static final FilterCreaturePermanent filter = new FilterCreaturePermanent("artifact creatures");

    static {
        filter.add(CardType.ARTIFACT.getPredicate());
    }

    public Species8472(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.CREATURE}, "{4}{G}{G}");

        this.subtype.add(SubType.INSECT);
        this.subtype.add(SubType.BEAST);
        this.power = new MageInt(7);
        this.toughness = new MageInt(5);

        // Strange new worlds -- When this creature enters, you gain life equal to the number of differently named lands you control.
        this.addAbility(new EntersBattlefieldTriggeredAbility(
                new GainLifeEffect(xValue).setText("you gain life equal to the number of differently named lands you control")
        ).withFlavorWord("Strange new worlds"));

        // This creature can't be blocked by artifact creatures.
        this.addAbility(new SimpleStaticAbility(new CantBeBlockedByCreaturesSourceEffect(filter, Duration.WhileOnBattlefield)));

        // This creature can't be the target of abilities from artifact sources your opponents control.
        this.addAbility(new SimpleStaticAbility(new Species8472Effect()));
    }

    private Species8472(final Species8472 card) {
        super(card);
    }

    @Override
    public Species8472 copy() {
        return new Species8472(this);
    }
}

class Species8472Effect extends ContinuousRuleModifyingEffectImpl {

    Species8472Effect() {
        super(Duration.WhileOnBattlefield, Outcome.Benefit);
        staticText = "{this} can't be the target of abilities from artifact sources your opponents control";
    }

    private Species8472Effect(final Species8472Effect o) {
        super(o);
    }

    @Override
    public Species8472Effect copy() {
        return new Species8472Effect(this);
    }

    @Override
    public boolean checksEventType(GameEvent event, Game game) {
        return event.getType() == GameEvent.EventType.TARGET;
    }

    @Override
    public boolean applies(GameEvent event, Ability source, Game game) {
        if (!event.getTargetId().equals(source.getSourceId())) {
            return false;
        }
        StackObject stackObject = game.getStack().getStackObject(event.getSourceId());
        if (!(stackObject instanceof StackAbility)) {
            return false;
        }
        Ability stackAbility = stackObject.getStackAbility();
        Permanent sourcePermanent = stackAbility.getSourcePermanentOrLKI(game);
        UUID sourceControllerId;
        if (sourcePermanent != null) {
            if (!sourcePermanent.isArtifact(game)) {
                return false;
            }
            sourceControllerId = sourcePermanent.getControllerId();
        } else {
            MageObject sourceObject = stackAbility.getSourceObject(game);
            if (sourceObject == null || !sourceObject.isArtifact(game)) {
                return false;
            }
            if (sourceObject instanceof StackObject) {
                sourceControllerId = ((StackObject) sourceObject).getControllerId();
            } else if (sourceObject instanceof CommandObject) {
                sourceControllerId = ((CommandObject) sourceObject).getControllerId();
            } else {
                sourceControllerId = stackAbility.getControllerId();
            }
        }
        return game.getOpponents(source.getControllerId()).contains(sourceControllerId);
    }
}
