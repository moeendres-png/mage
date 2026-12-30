package org.mage.test.cards.single.fra;

import mage.constants.PhaseStep;
import mage.constants.Zone;

import org.junit.Test;
import org.mage.test.player.TestPlayer;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class LootTheAnomalyTest extends CardTestPlayerBase {

    @Test
    public void negativePowerDealsDamage() {
        addCard(Zone.BATTLEFIELD, playerA, "Loot, the Anomaly");
        attack(1, playerA, "Loot, the Anomaly");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertPowerToughness(playerA, "Loot, the Anomaly", -2, 4);
        assertLife(playerB, 20 - 2);
    }

    @Test
    public void thresholdBoostAndBlock() {
        addCard(Zone.BATTLEFIELD, playerA, "Loot, the Anomaly");
        addCard(Zone.BATTLEFIELD, playerA, "Memnite");
        addCard(Zone.GRAVEYARD, playerA, "Island", 7);
        addCard(Zone.BATTLEFIELD, playerB, "Hill Giant"); // 3/3
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "<i>Threshold</i>", TestPlayer.NO_TARGET);
        setChoice(playerA, "Memnite");
        attack(1, playerA, "Loot, the Anomaly");
        block(1, playerB, "Hill Giant", "Loot, the Anomaly");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertPowerToughness(playerA, "Loot, the Anomaly", -4, 4);
        assertGraveyardCount(playerA, "Memnite", 1);
        assertGraveyardCount(playerB, "Hill Giant", 1);
    }

    @Test
    public void noThreshold() {
        addCard(Zone.BATTLEFIELD, playerA, "Loot, the Anomaly");
        addCard(Zone.BATTLEFIELD, playerA, "Memnite");
        addCard(Zone.GRAVEYARD, playerA, "Island", 6);
        checkPlayableAbility("six cards", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "<i>Threshold</i>", false);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

    }

    @Test
    public void otherNegativeCreatureDealsNothing() {
        addCard(Zone.BATTLEFIELD, playerA, "Loot, the Anomaly");
        addCard(Zone.BATTLEFIELD, playerA, "Char-Rumbler"); // -1/3 double strike
        attack(1, playerA, "Char-Rumbler");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertLife(playerB, 20);
    }
}
