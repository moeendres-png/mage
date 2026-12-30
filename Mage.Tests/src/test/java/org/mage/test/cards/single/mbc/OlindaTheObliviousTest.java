package org.mage.test.cards.single.mbc;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.counters.CounterType;

import org.junit.Test;
import org.mage.test.serverside.base.CardTestCommander4Players;

/**
 * @author commander-lab
 */
public class OlindaTheObliviousTest extends CardTestCommander4Players {

    @Test
    public void eachOpponentLosesLifeWhileOdor() {
        addCard(Zone.HAND, playerA, "Olinda the Oblivious");
        addCard(Zone.HAND, playerA, "Murder");
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 7);
        addCard(Zone.BATTLEFIELD, playerB, "Grizzly Bears");
        addCard(Zone.BATTLEFIELD, playerC, "Hill Giant");
        addCard(Zone.BATTLEFIELD, playerC, "Vampire Hexmage");
        addCard(Zone.BATTLEFIELD, playerD, "Serra Angel");
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Olinda the Oblivious");
        // opponents in turn order
        addTarget(playerA, "Serra Angel");
        addTarget(playerA, "Hill Giant");
        addTarget(playerA, "Grizzly Bears");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Murder", "Olinda the Oblivious");
        activateAbility(2, PhaseStep.PRECOMBAT_MAIN, playerC, "Sacrifice {this}: Remove all counters", "Hill Giant");

        setStrictChooseMode(true);
        setStopAt(5, PhaseStep.UPKEEP);
        execute();

        assertCounterCount(playerD, "Serra Angel", CounterType.ODOR, 1);
        assertLife(playerA, 20);
        assertLife(playerD, 20 - 2);
        assertLife(playerB, 20 - 2);
        assertLife(playerC, 20);
    }
}
