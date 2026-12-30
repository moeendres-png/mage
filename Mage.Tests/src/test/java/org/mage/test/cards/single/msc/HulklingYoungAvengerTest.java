package org.mage.test.cards.single.msc;

import mage.abilities.keyword.DeathtouchAbility;
import mage.abilities.keyword.FlyingAbility;
import mage.abilities.keyword.VigilanceAbility;
import mage.constants.PhaseStep;
import mage.constants.Zone;

import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class HulklingYoungAvengerTest extends CardTestPlayerBase {

    @Test
    public void copyUntilEndOfTurn() {
        addCard(Zone.BATTLEFIELD, playerA, "Hulkling, Young Avenger");
        addCard(Zone.BATTLEFIELD, playerB, "Typhoid Rats"); // 1/1 deathtouch
        addCard(Zone.BATTLEFIELD, playerB, "Serra Angel");
        addCard(Zone.HAND, playerA, "Lightning Bolt", 2);
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 2);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Lightning Bolt", playerB);
        addTarget(playerA, "Typhoid Rats");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        checkAbility("deathtouch", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Hulkling, Young Avenger", DeathtouchAbility.class, true);
        checkAbility("flying", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Hulkling, Young Avenger", FlyingAbility.class, true);
        checkPT("4/4", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Hulkling, Young Avenger", 4, 4);
        castSpell(1, PhaseStep.BEGIN_COMBAT, playerA, "Lightning Bolt", playerB); // the copy has the ability too
        addTarget(playerA, "Serra Angel");
        waitStackResolved(1, PhaseStep.BEGIN_COMBAT);
        checkAbility("vigilance", 1, PhaseStep.BEGIN_COMBAT, playerA, "Hulkling, Young Avenger", VigilanceAbility.class, true);
        checkAbility("no more deathtouch", 1, PhaseStep.BEGIN_COMBAT, playerA, "Hulkling, Young Avenger", DeathtouchAbility.class, false);

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.UPKEEP);
        execute();

        assertAbility(playerA, "Hulkling, Young Avenger", VigilanceAbility.getInstance(), false);
        assertPowerToughness(playerA, "Hulkling, Young Avenger", 4, 4);
        assertLife(playerB, 20 - 3 - 3);
    }
}
