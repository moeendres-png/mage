package org.mage.test.cards.single.tla;

import mage.constants.PhaseStep;
import mage.constants.Zone;

import org.junit.Assert;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class SecretOfBloodbendingTest extends CardTestPlayerBase {

    @Test
    public void controlCombatPhaseOnly() {
        addCard(Zone.HAND, playerA, "Secret of Bloodbending");
        addCard(Zone.BATTLEFIELD, playerA, "Island", 4);
        addCard(Zone.BATTLEFIELD, playerB, "Grizzly Bears");
        addCard(Zone.BATTLEFIELD, playerA, "Hill Giant");
        setChoice(playerA, false); // no waterbend
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Secret of Bloodbending", playerB);
        runCode("main 1", 2, PhaseStep.PRECOMBAT_MAIN, playerB, (info, player, game) -> Assert.assertTrue(info, game.getPlayer(playerB.getId()).isGameUnderControl()));
        runCode("combat", 2, PhaseStep.BEGIN_COMBAT, playerA, (info, player, game) -> Assert.assertEquals(info, playerA.getId(), game.getPlayer(playerB.getId()).getTurnControlledBy()));
        runCode("main 2", 2, PhaseStep.POSTCOMBAT_MAIN, playerB, (info, player, game) -> Assert.assertTrue(info, game.getPlayer(playerB.getId()).isGameUnderControl()));
        runCode("next combat", 4, PhaseStep.BEGIN_COMBAT, playerB, (info, player, game) -> Assert.assertTrue(info, game.getPlayer(playerB.getId()).isGameUnderControl()));

        setStrictChooseMode(true);
        setStopAt(4, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertExileCount(playerA, "Secret of Bloodbending", 1);
    }

    @Test
    public void controlWholeTurn() {
        addCard(Zone.HAND, playerA, "Secret of Bloodbending");
        addCard(Zone.BATTLEFIELD, playerA, "Island", 14);
        setChoice(playerA, true); // waterbend
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Secret of Bloodbending", playerB);
        runCode("upkeep", 2, PhaseStep.UPKEEP, playerA, (info, player, game) -> Assert.assertEquals(info, playerA.getId(), game.getPlayer(playerB.getId()).getTurnControlledBy()));
        runCode("main 2", 2, PhaseStep.POSTCOMBAT_MAIN, playerA, (info, player, game) -> Assert.assertEquals(info, playerA.getId(), game.getPlayer(playerB.getId()).getTurnControlledBy()));
        runCode("next turn", 3, PhaseStep.PRECOMBAT_MAIN, playerA, (info, player, game) -> Assert.assertTrue(info, game.getPlayer(playerB.getId()).isGameUnderControl()));

        setStrictChooseMode(true);
        setStopAt(3, PhaseStep.BEGIN_COMBAT);
        execute();

        assertExileCount(playerA, "Secret of Bloodbending", 1);
    }
}
