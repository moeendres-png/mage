package org.mage.test.cards.single.msc;

import mage.constants.PhaseStep;
import mage.constants.Zone;

import org.junit.Test;
import org.mage.test.player.TestPlayer;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class StrategicInterventionTest extends CardTestPlayerBase {

    @Test
    public void boostsAloneAttackerAndTapsBlocker() {
        addCard(Zone.BATTLEFIELD, playerA, "Strategic Intervention");
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears");
        addCard(Zone.BATTLEFIELD, playerB, "Hill Giant");
        attack(1, playerA, "Grizzly Bears");
        addTarget(playerA, "Hill Giant");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_COMBAT);
        execute();

        assertLife(playerB, 20 - 3);
        assertTapped("Hill Giant", true);
        assertPowerToughness(playerB, "Hill Giant", 3, 3);
    }

    @Test
    public void boostsWithoutTarget() {
        addCard(Zone.BATTLEFIELD, playerA, "Strategic Intervention");
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears");
        attack(1, playerA, "Grizzly Bears");
        addTarget(playerA, TestPlayer.TARGET_SKIP);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_COMBAT);
        execute();

        assertLife(playerB, 20 - 3);
    }

    @Test
    public void nothingForTwoAttackers() {
        addCard(Zone.BATTLEFIELD, playerA, "Strategic Intervention");
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears", 2);
        attack(1, playerA, "Grizzly Bears");
        attack(1, playerA, "Grizzly Bears");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_COMBAT);
        execute();

        assertLife(playerB, 20 - 4);
    }
}
