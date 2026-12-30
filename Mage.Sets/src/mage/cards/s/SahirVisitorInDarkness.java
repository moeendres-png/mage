package mage.cards.s;

import mage.MageInt;
import mage.abilities.Ability;
import mage.abilities.TriggeredAbilityImpl;
import mage.abilities.condition.Condition;
import mage.abilities.condition.common.SourceOnBattlefieldOrCommandZoneCondition;
import mage.abilities.effects.common.DamageControllerEffect;
import mage.abilities.effects.common.DrawCardSourceControllerEffect;
import mage.abilities.effects.common.IfAbilityHasResolvedXTimesEffect;
import mage.abilities.effects.common.counter.AddCountersSourceEffect;
import mage.abilities.triggers.BeginningOfUpkeepTriggeredAbility;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.AbilityWord;
import mage.constants.CardType;
import mage.constants.SubType;
import mage.constants.SuperType;
import mage.constants.TargetController;
import mage.constants.Zone;
import mage.counters.CounterType;
import mage.game.Game;
import mage.game.events.GameEvent;
import mage.game.events.LifeLostEvent;
import mage.watchers.common.AbilityResolvedWatcher;

import java.util.UUID;

/**
 * @author commander-lab
 */
public final class SahirVisitorInDarkness extends CardImpl {

    public SahirVisitorInDarkness(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.CREATURE}, "{1}{B}{B}");

        this.supertype.add(SuperType.LEGENDARY);
        this.subtype.add(SubType.HUMAN);
        this.subtype.add(SubType.WIZARD);
        this.power = new MageInt(3);
        this.toughness = new MageInt(3);

        // Eminence -- At the beginning of your upkeep, Sahir deals 1 damage to you. This ability triggers only if Sahir is in the command zone or on the battlefield.
        this.addAbility(new BeginningOfUpkeepTriggeredAbility(
                Zone.ALL, TargetController.YOU,
                new DamageControllerEffect(1).setText("{this} deals 1 damage to you. " +
                        "This ability triggers only if {this} is in the command zone or on the battlefield"), false
        ).withTriggerCondition(SahirVisitorInDarknessCondition.instance).setAbilityWord(AbilityWord.EMINENCE));

        // Whenever a source you control deals exactly 1 damage to you and whenever a spell or ability you control causes you to lose exactly 1 life, put a +1/+1 counter on Sahir. If this is the second time this ability has resolved this turn, draw a card.
        Ability ability = new SahirVisitorInDarknessTriggeredAbility();
        ability.addEffect(new IfAbilityHasResolvedXTimesEffect(2, new DrawCardSourceControllerEffect(1)));
        this.addAbility(ability, new AbilityResolvedWatcher());
    }

    private SahirVisitorInDarkness(final SahirVisitorInDarkness card) {
        super(card);
    }

    @Override
    public SahirVisitorInDarkness copy() {
        return new SahirVisitorInDarkness(this);
    }
}

enum SahirVisitorInDarknessCondition implements Condition {
    instance;

    @Override
    public boolean apply(Game game, Ability source) {
        return SourceOnBattlefieldOrCommandZoneCondition.instance.apply(game, source);
    }

    @Override
    public String toString() {
        return ""; // the text is part of the effect
    }
}

class SahirVisitorInDarknessTriggeredAbility extends TriggeredAbilityImpl {

    SahirVisitorInDarknessTriggeredAbility() {
        super(Zone.BATTLEFIELD, new AddCountersSourceEffect(CounterType.P1P1.createInstance()));
        setTriggerPhrase("Whenever a source you control deals exactly 1 damage to you and " +
                "whenever a spell or ability you control causes you to lose exactly 1 life, ");
    }

    private SahirVisitorInDarknessTriggeredAbility(final SahirVisitorInDarknessTriggeredAbility o) {
        super(o);
    }

    @Override
    public SahirVisitorInDarknessTriggeredAbility copy() {
        return new SahirVisitorInDarknessTriggeredAbility(this);
    }

    @Override
    public boolean checkEventType(GameEvent event, Game game) {
        return event.getType() == GameEvent.EventType.DAMAGED_PLAYER
                || event.getType() == GameEvent.EventType.LOST_LIFE;
    }

    @Override
    public boolean checkTrigger(GameEvent event, Game game) {
        if (event.getAmount() != 1 || !isControlledBy(event.getTargetId())) {
            return false;
        }
        if (event.getType() == GameEvent.EventType.DAMAGED_PLAYER) {
            return isControlledBy(game.getControllerId(event.getSourceId()));
        }
        // the life loss by damage is already covered by the damage part, and the payment of a cost is an action
        // of the player and not caused by the spell or ability
        LifeLostEvent lostEvent = (LifeLostEvent) event;
        return lostEvent.getCause() == LifeLostEvent.Cause.EFFECT
                && isControlledBy(game.getControllerId(event.getSourceId()));
    }
}
