package org.mage.test.cards.single.mbc;

import mage.constants.PhaseStep;
import mage.constants.Zone;

import org.junit.Test;
import org.mage.test.serverside.base.CardTestCommander4Players;

/**
 * @author commander-lab
 */
public class MissHighwaterTest extends CardTestCommander4Players {

    @Test
    public void contractAndLoss() {
        addCard(Zone.BATTLEFIELD, playerA, "Miss Highwater");
        addCard(Zone.HAND, playerD, "Island", 3);
        addCard(Zone.BATTLEFIELD, playerD, "Grizzly Bears", 2);
        addCard(Zone.BATTLEFIELD, playerD, "Sol Ring");
        addCard(Zone.BATTLEFIELD, playerD, "Glorious Anthem");
        addCard(Zone.BATTLEFIELD, playerD, "Forest");
        attack(1, playerA, "Miss Highwater", playerD);
        setChoice(playerD, true); // sign the contract
        checkHandCount("seven", 1, PhaseStep.POSTCOMBAT_MAIN, playerD, 7);
        checkGraveyardCount("discarded", 1, PhaseStep.POSTCOMBAT_MAIN, playerD, "Island", 3);
        concede(1, PhaseStep.POSTCOMBAT_MAIN, playerD);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertLostTheGame(playerD);
        assertPermanentCount(playerA, "Grizzly Bears", 2);
        assertPermanentCount(playerA, "Sol Ring", 1);
        assertPermanentCount(playerA, "Glorious Anthem", 0);
        assertPermanentCount(playerA, "Forest", 0);
    }

    @Test
    public void lossByDamage() {
        addCard(Zone.BATTLEFIELD, playerA, "Miss Highwater");
        addCard(Zone.BATTLEFIELD, playerD, "Grizzly Bears", 2);
        addCard(Zone.HAND, playerA, "Lava Axe");
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 5);
        setLife(playerD, 10);
        attack(1, playerA, "Miss Highwater", playerD);
        setChoice(playerD, true);
        castSpell(1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Lava Axe", playerD);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertLostTheGame(playerD);
        assertPermanentCount(playerA, "Grizzly Bears", 2);
    }

    @Test
    public void declineAndLoss() {
        addCard(Zone.BATTLEFIELD, playerA, "Miss Highwater");
        addCard(Zone.HAND, playerD, "Island", 3);
        addCard(Zone.BATTLEFIELD, playerD, "Grizzly Bears", 2);
        attack(1, playerA, "Miss Highwater", playerD);
        setChoice(playerD, false);
        checkHandCount("three", 1, PhaseStep.POSTCOMBAT_MAIN, playerD, 3);
        concede(1, PhaseStep.POSTCOMBAT_MAIN, playerD);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertPermanentCount(playerA, "Grizzly Bears", 0);
    }
}
