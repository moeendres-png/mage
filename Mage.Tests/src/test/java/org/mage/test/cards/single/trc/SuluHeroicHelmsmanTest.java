package org.mage.test.cards.single.trc;

import mage.abilities.common.CrewIncreasedPowerAbility;
import mage.abilities.common.SimpleStaticAbility;
import mage.abilities.effects.common.continuous.GainAbilityControlledEffect;
import mage.abilities.keyword.CrewAbility;
import mage.constants.CardType;
import mage.constants.Duration;
import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.counters.CounterType;
import mage.filter.StaticFilters;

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
    public void crewWithAnotherModifier() {
        // 2 * 3 + 2 = 8
        addCard(Zone.BATTLEFIELD, playerA, "Sulu, Heroic Helmsman");
        addCustomCardWithAbility("crew helper", playerA, new SimpleStaticAbility(new GainAbilityControlledEffect(
                new CrewIncreasedPowerAbility(), Duration.WhileOnBattlefield, StaticFilters.FILTER_PERMANENT_CREATURES)));
        addCustomCardWithAbility("big vehicle", playerA, new CrewAbility(8), null, CardType.ARTIFACT, "", Zone.BATTLEFIELD);
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Crew 8");
        setChoice(playerA, "Sulu, Heroic Helmsman");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertTapped("Sulu, Heroic Helmsman", true); // the cost was paid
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
