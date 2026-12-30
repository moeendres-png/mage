package org.mage.test.cards.single.mbc;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.counters.CounterType;

import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class SahirVisitorInDarknessTest extends CardTestPlayerBase {

    @Test
    public void upkeepAndDraw() {
        addCard(Zone.BATTLEFIELD, playerA, "Sahir, Visitor in Darkness");
        addCard(Zone.BATTLEFIELD, playerA, "Mana Confluence"); // pays life as a cost: no trigger
        addCard(Zone.BATTLEFIELD, playerA, "City of Brass"); // deals 1 damage to you
        activateManaAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}, Pay 1 life");
        setChoice(playerA, "Red");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        checkPermanentCounters("one", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Sahir, Visitor in Darkness", CounterType.P1P1, 1);
        checkHandCount("no draw yet", 1, PhaseStep.PRECOMBAT_MAIN, playerA, 0);
        activateManaAbility(1, PhaseStep.BEGIN_COMBAT, playerA, "{T}: Add one mana of any color");
        setChoice(playerA, "Red");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertCounterCount(playerA, "Sahir, Visitor in Darkness", CounterType.P1P1, 2);
        assertHandCount(playerA, 1);
        assertLife(playerA, 20 - 1 - 1 - 1);
    }

    @Test
    public void lifeLossByOwnAbility() {
        addCard(Zone.HAND, playerA, "Sahir, Visitor in Darkness");
        addCard(Zone.HAND, playerA, "Night's Whisper"); // lose 2 life
        addCard(Zone.BATTLEFIELD, playerA, "Phyrexian Arena"); // draw a card and lose 1 life
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 5);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Sahir, Visitor in Darkness", true);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Night's Whisper", true);
        checkPermanentCounters("not for 2 life", 1, PhaseStep.BEGIN_COMBAT, playerA, "Sahir, Visitor in Darkness", CounterType.P1P1, 0);
        setChoice(playerA, "<i>Eminence"); // order of the upkeep triggers

        setStrictChooseMode(true);
        setStopAt(3, PhaseStep.DRAW);
        execute();

        assertCounterCount(playerA, "Sahir, Visitor in Darkness", CounterType.P1P1, 2);
        assertLife(playerA, 20 - 1 - 2 - 1 - 1);
    }

    @Test
    public void eminenceNotInHand() {
        addCard(Zone.HAND, playerA, "Sahir, Visitor in Darkness");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertLife(playerA, 20);
    }
}
