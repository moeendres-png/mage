package mage.abilities;

import mage.constants.Duration;
import mage.game.Game;
import mage.game.events.GameEvent;

import java.util.ArrayList;

/**
 * @author BetaSteward_at_googlemail.com
 */
public class DelayedTriggeredAbilities extends AbilitiesImpl<DelayedTriggeredAbility> {

    public DelayedTriggeredAbilities() {
    }

    protected DelayedTriggeredAbilities(final DelayedTriggeredAbilities abilities) {
        super(abilities);
    }

    @Override
    public DelayedTriggeredAbilities copy() {
        return new DelayedTriggeredAbilities(this);
    }

    public void checkTriggers(GameEvent event, Game game) {
        // TODO: add same integrity checks as TriggeredAbilities?!
        if (this.isEmpty()) {
            return;
        }
        // A trigger can fire further events (e.g. a triggered mana ability resolves at once), and
        // those come back here and change this list. So run over a copy.
        int changes = modCount;
        for (DelayedTriggeredAbility ability : new ArrayList<>(this)) {
            if (modCount != changes && this.stream().noneMatch(other -> other == ability)) {
                continue; // removed by such an event
            }
            if (ability.getDuration() == Duration.Custom) {
                if (ability.isInactive(game)) {
                    removeSame(ability);
                    continue;
                }
            }
            if (!ability.checkEventType(event, game)) {
                continue;
            }
            if (ability.checkTrigger(event, game)) {
                ability.trigger(game, ability.controllerId, event);
                if (ability.getTriggerOnlyOnce()) {
                    removeSame(ability);
                }
            }
        }
    }

    private void removeSame(DelayedTriggeredAbility ability) {
        this.removeIf(other -> other == ability);
    }

    public void removeEndOfTurnAbilities(Game game) {
        this.removeIf(ability -> ability.getDuration() == Duration.EndOfTurn); // TODO: add Duration.EndOfYourTurn like effects
    }

    public void removeStartOfNewTurn(Game game) {
        this.removeIf(ability -> ability.getDuration() == Duration.UntilYourNextTurn
                && game.getActivePlayerId().equals(ability.getControllerId())
        );
    }

    public void removeEndOfCombatAbilities() {
        this.removeIf(ability -> ability.getDuration() == Duration.EndOfCombat);
    }
}

