package org.mage.test.cards.single.tla;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Assert;
import org.junit.Test;
import org.mage.test.player.TestPlayer;
import org.mage.test.serverside.base.CardTestCommander4Players;

/**
 * One player controls the whole turn of a player, another one only its combat phase, and one of them leaves the game
 * (800.4a). Turn order: A - D - C - B
 *
 * @author commander-lab
 */
public class SecretOfBloodbendingMultiplayerTest extends CardTestCommander4Players {

    private void prepare() {
        setStrictChooseMode(true); // a computer player cannot control another player
        addCard(Zone.HAND, playerA, "Secret of Bloodbending");
        addCard(Zone.BATTLEFIELD, playerA, "Island", 14);
        addCard(Zone.HAND, playerD, "Secret of Bloodbending");
        addCard(Zone.BATTLEFIELD, playerD, "Island", 4);

        setChoice(playerA, true); // waterbend: the whole turn
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Secret of Bloodbending", playerC);
        setChoice(playerD, false); // no waterbend: the combat phase
        castSpell(2, PhaseStep.PRECOMBAT_MAIN, playerD, "Secret of Bloodbending", playerC);
        assertController("main 1", PhaseStep.PRECOMBAT_MAIN, playerA);
        assertController("combat", PhaseStep.BEGIN_COMBAT, playerD);
    }

    private void assertController(String info, PhaseStep step, TestPlayer expected) {
        runCode(info, 3, step, playerB, (i, player, game) -> Assert.assertEquals(i,
                expected.getId(), game.getPlayer(playerC.getId()).getTurnControlledBy()));
    }

    @Test
    public void bothStay() {
        prepare();
        assertController("main 2", PhaseStep.POSTCOMBAT_MAIN, playerA);

        setStopAt(3, PhaseStep.END_TURN);
        execute();
    }

    @Test
    public void controllerOfTheTurnLeaves() {
        prepare();
        concede(3, PhaseStep.DECLARE_ATTACKERS, playerA);
        assertController("still the combat phase", PhaseStep.END_COMBAT, playerD);
        assertController("main 2", PhaseStep.POSTCOMBAT_MAIN, playerC);

        setStopAt(3, PhaseStep.END_TURN);
        execute();
    }

    @Test
    public void controllerOfThePhaseLeaves() {
        prepare();
        concede(3, PhaseStep.DECLARE_ATTACKERS, playerD);
        assertController("back to the controller of the turn", PhaseStep.END_COMBAT, playerA);
        assertController("main 2", PhaseStep.POSTCOMBAT_MAIN, playerA);

        setStopAt(3, PhaseStep.END_TURN);
        execute();
    }
}
