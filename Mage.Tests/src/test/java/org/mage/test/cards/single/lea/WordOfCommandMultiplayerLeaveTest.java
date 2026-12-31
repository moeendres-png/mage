package org.mage.test.cards.single.lea;

import mage.abilities.Ability;
import mage.abilities.common.SimpleStaticAbility;
import mage.abilities.effects.ReplacementEffectImpl;
import mage.constants.Duration;
import mage.constants.Outcome;
import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.game.Game;
import mage.game.events.GameEvent;
import org.junit.Assert;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestCommander4Players;

import java.util.UUID;

/**
 * Verifies CR 800.4a / 723: when the controller of Word of Command leaves the game while
 * Word of Command or the commanded spell resolves (or while the commanded spell is on the stack),
 * another player's whole-turn control of the targeted player is preserved.
 * <p>
 * Turn order in CardTestCommander4Players: A - D - C - B.
 *
 * @author commander-lab
 */
public class WordOfCommandMultiplayerLeaveTest extends CardTestCommander4Players {

    private static final class LeaveOnEventEffect extends ReplacementEffectImpl {

        private final GameEvent.EventType triggerType;
        private final UUID leavingPlayerId;
        private final UUID expectedEventPlayerId;
        private boolean fired = false;

        LeaveOnEventEffect(GameEvent.EventType triggerType, UUID leavingPlayerId, UUID expectedEventPlayerId) {
            super(Duration.WhileOnBattlefield, Outcome.Neutral);
            this.triggerType = triggerType;
            this.leavingPlayerId = leavingPlayerId;
            this.expectedEventPlayerId = expectedEventPlayerId;
        }

        private LeaveOnEventEffect(final LeaveOnEventEffect effect) {
            super(effect);
            this.triggerType = effect.triggerType;
            this.leavingPlayerId = effect.leavingPlayerId;
            this.expectedEventPlayerId = effect.expectedEventPlayerId;
            this.fired = effect.fired;
        }

        @Override
        public LeaveOnEventEffect copy() {
            return new LeaveOnEventEffect(this);
        }

        @Override
        public boolean checksEventType(GameEvent event, Game game) {
            return !fired && event.getType() == triggerType;
        }

        @Override
        public boolean applies(GameEvent event, Ability source, Game game) {
            if (fired) {
                return false;
            }
            if (expectedEventPlayerId != null && !expectedEventPlayerId.equals(event.getPlayerId())) {
                return false;
            }
            return true;
        }

        @Override
        public boolean replaceEvent(GameEvent event, Ability source, Game game) {
            fired = true;
            game.concede(leavingPlayerId);
            return false;
        }
    }

    private void setupMindslaverOnTurn3ForCByD() {
        setStrictChooseMode(true);
        // Turn 2 (playerD): activate Mindslaver targeting playerC so D controls C's turn 3.
        addCard(Zone.BATTLEFIELD, playerD, "Mindslaver", 1);
        addCard(Zone.BATTLEFIELD, playerD, "Island", 4);
        activateAbility(2, PhaseStep.PRECOMBAT_MAIN, playerD, "{4}, {T}, Sacrifice {this}: You control target player", playerC);
    }

    @Test
    public void controllerLeavesWhileWordOfCommandResolvesPreservesWholeTurnControl() {
        setupMindslaverOnTurn3ForCByD();

        addCard(Zone.HAND, playerA, "Word of Command");
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 2);
        addCard(Zone.HAND, playerC, "Shock");
        addCard(Zone.BATTLEFIELD, playerC, "Mountain", 1);
        // Simulate player A leaving the game synchronously while player C casts Shock
        // during Word of Command's resolution (so Word of Command leaves the stack before apply() ends).
        addCustomCardWithAbility("leave-on-cast", playerB,
                new SimpleStaticAbility(new LeaveOnEventEffect(GameEvent.EventType.CAST_SPELL, playerA.getId(), playerC.getId())));

        castSpell(3, PhaseStep.PRECOMBAT_MAIN, playerA, "Word of Command", playerC);
        setChoice(playerA, "Shock");
        setChoice(playerA, true); // acknowledge control of C
        addTarget(playerC, playerB);

        runCode("D still controls C in main 1 after A left during Word of Command",
                3, PhaseStep.PRECOMBAT_MAIN, playerB, (info, player, game) -> {
                    Assert.assertEquals(info, playerD.getId(), game.getPlayer(playerC.getId()).getTurnControlledBy());
                    Assert.assertFalse("C must remain under D's control", game.getPlayer(playerC.getId()).isGameUnderControl());
                });
        runCode("D still controls C in combat",
                3, PhaseStep.BEGIN_COMBAT, playerB, (info, player, game) ->
                        Assert.assertEquals(info, playerD.getId(), game.getPlayer(playerC.getId()).getTurnControlledBy()));

        setStopAt(3, PhaseStep.END_TURN);
        execute();
    }

    @Test
    public void controllerLeavesBeforeCommandedSpellResolvesDoesNotRetakeOrDropControl() {
        setupMindslaverOnTurn3ForCByD();

        addCard(Zone.HAND, playerA, "Word of Command");
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 2);
        addCard(Zone.HAND, playerC, "Shock");
        addCard(Zone.BATTLEFIELD, playerC, "Mountain", 1);
        final UUID[] controllerDuringShock = new UUID[1];
        addCustomCardWithAbility("observe-during-shock", playerB,
                new SimpleStaticAbility(new ReplacementEffectImpl(Duration.WhileOnBattlefield, Outcome.Neutral) {
                    @Override
                    public ReplacementEffectImpl copy() {
                        return this;
                    }

                    @Override
                    public boolean checksEventType(GameEvent event, Game game) {
                        return event.getType() == GameEvent.EventType.DAMAGE_PLAYER;
                    }

                    @Override
                    public boolean applies(GameEvent event, Ability source, Game game) {
                        return controllerDuringShock[0] == null;
                    }

                    @Override
                    public boolean replaceEvent(GameEvent event, Ability source, Game game) {
                        controllerDuringShock[0] = game.getPlayer(playerC.getId()).getTurnControlledBy();
                        return false;
                    }
                }));

        castSpell(3, PhaseStep.PRECOMBAT_MAIN, playerA, "Word of Command", playerC);
        setChoice(playerA, "Shock");
        setChoice(playerA, true); // acknowledge control of C
        addTarget(playerC, playerB);
        // Word of Command resolves first, leaving C's Shock on the stack (commandedBy = A).
        waitStackResolved(3, PhaseStep.PRECOMBAT_MAIN, 1);
        concede(3, PhaseStep.PRECOMBAT_MAIN, playerA);

        runCode("D still controls C after Shock resolves without departed A",
                3, PhaseStep.BEGIN_COMBAT, playerB, (info, player, game) -> {
                    Assert.assertEquals("Departed A must not retake control during Shock.resolve()",
                            playerD.getId(), controllerDuringShock[0]);
                    Assert.assertEquals(info, playerD.getId(), game.getPlayer(playerC.getId()).getTurnControlledBy());
                    Assert.assertFalse("C must remain under D's control", game.getPlayer(playerC.getId()).isGameUnderControl());
                });

        setStopAt(3, PhaseStep.END_TURN);
        execute();
        assertLife(playerB, 20 - 2);
    }

    @Test
    public void controllerLeavesDuringCommandedSpellResolutionPreservesWholeTurnControl() {
        setupMindslaverOnTurn3ForCByD();

        addCard(Zone.HAND, playerA, "Word of Command");
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 2);
        addCard(Zone.HAND, playerC, "Shock");
        addCard(Zone.BATTLEFIELD, playerC, "Mountain", 1);
        // Player A leaves synchronously when Shock deals damage during Shock.resolve()
        // before GameImpl.resetControlAfterSpellResolve() executes.
        addCustomCardWithAbility("leave-on-damage", playerB,
                new SimpleStaticAbility(new LeaveOnEventEffect(GameEvent.EventType.DAMAGE_PLAYER, playerA.getId(), null)));

        castSpell(3, PhaseStep.PRECOMBAT_MAIN, playerA, "Word of Command", playerC);
        setChoice(playerA, "Shock");
        setChoice(playerA, true); // acknowledge control of C
        addTarget(playerC, playerB);

        runCode("D still controls C after A left during Shock resolution",
                3, PhaseStep.BEGIN_COMBAT, playerB, (info, player, game) -> {
                    Assert.assertEquals(info, playerD.getId(), game.getPlayer(playerC.getId()).getTurnControlledBy());
                    Assert.assertFalse("C must remain under D's control", game.getPlayer(playerC.getId()).isGameUnderControl());
                });

        setStopAt(3, PhaseStep.END_TURN);
        execute();
    }
}
