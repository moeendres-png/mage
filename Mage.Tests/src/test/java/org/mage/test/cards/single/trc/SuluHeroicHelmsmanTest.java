package org.mage.test.cards.single.trc;

import mage.constants.CardType;
import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.counters.CounterType;

import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class SuluHeroicHelmsmanTest extends CardTestPlayerBase {

    @Test
    public void crew() {
        addCard(Zone.BATTLEFIELD, playerA, "Sulu, Heroic Helmsman");
        addCard(Zone.BATTLEFIELD, playerA, "Colossal Plow"); // crew 6
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Crew 6");
        setChoice(playerA, "Sulu, Heroic Helmsman");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertType("Colossal Plow", CardType.CREATURE, true);
        assertPowerToughness(playerA, "Sulu, Heroic Helmsman", 2, 2);
    }

    @Test
    public void station() {
        addCard(Zone.BATTLEFIELD, playerA, "Sulu, Heroic Helmsman");
        addCard(Zone.BATTLEFIELD, playerA, "Galvanizing Sawship"); // 3+
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Station");
        setChoice(playerA, "Sulu, Heroic Helmsman");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertCounterCount(playerA, "Galvanizing Sawship", CounterType.CHARGE, 6);
    }
}
