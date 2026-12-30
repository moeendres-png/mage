package org.mage.test.cards.single.msc;

import mage.abilities.keyword.FlyingAbility;
import mage.constants.PhaseStep;
import mage.constants.Zone;

import org.junit.Assert;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class QuantumReductionTest extends CardTestPlayerBase {

    @Test
    public void flashWithTeamwork() {
        addCard(Zone.HAND, playerA, "Quantum Reduction");
        addCard(Zone.BATTLEFIELD, playerA, "Island", 2);
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears");
        addCard(Zone.BATTLEFIELD, playerB, "Serra Angel");
        castSpell(2, PhaseStep.PRECOMBAT_MAIN, playerA, "Quantum Reduction", "Serra Angel");
        setChoice(playerA, true); // teamwork
        setChoice(playerA, "Grizzly Bears");

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.BEGIN_COMBAT);
        execute();

        assertTapped("Grizzly Bears", true);
        assertPowerToughness(playerB, "Serra Angel", 4 - 5, 4);
        assertAbility(playerB, "Serra Angel", FlyingAbility.getInstance(), false);
    }

    @Test
    public void noFlashWithoutTeamwork() {
        addCard(Zone.HAND, playerA, "Quantum Reduction");
        addCard(Zone.BATTLEFIELD, playerA, "Island", 2);
        addCard(Zone.BATTLEFIELD, playerB, "Serra Angel");
        castSpell(2, PhaseStep.PRECOMBAT_MAIN, playerA, "Quantum Reduction", "Serra Angel");
        setStopAt(2, PhaseStep.BEGIN_COMBAT);
        setStrictChooseMode(true);
        try {
        execute();
        Assert.fail("must not be castable without teamwork");
        } catch (AssertionError e) {
        Assert.assertTrue(e.getMessage(), e.getMessage().contains("Can't find ability to activate command: Cast Quantum Reduction"));
        }
        assertHandCount(playerA, "Quantum Reduction", 1);
    }

    @Test
    public void sorcerySpeedWithoutTeamwork() {
        addCard(Zone.HAND, playerA, "Quantum Reduction");
        addCard(Zone.BATTLEFIELD, playerA, "Island", 2);
        addCard(Zone.BATTLEFIELD, playerB, "Serra Angel");
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Quantum Reduction", "Serra Angel");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertPowerToughness(playerB, "Serra Angel", 4 - 5, 4);
    }
}
