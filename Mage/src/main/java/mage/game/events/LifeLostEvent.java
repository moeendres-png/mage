package mage.game.events;

import mage.abilities.Ability;

import java.util.UUID;

/**
 * @author jimga150
 */
public class LifeLostEvent extends GameEvent {

    public enum Cause {
        DAMAGE,
        PAYMENT,
        EFFECT
    }

    private final Cause cause;

    public LifeLostEvent(UUID playerId, Ability source, int amount, boolean atCombat) {
        this(playerId, source, amount, atCombat, Cause.EFFECT);
    }

    public LifeLostEvent(UUID playerId, Ability source, int amount, boolean atCombat, Cause cause) {
        super(GameEvent.EventType.LOST_LIFE, playerId, source, playerId, amount, atCombat);
        this.cause = cause;
    }

    public Cause getCause() {
        return cause;
    }

}
