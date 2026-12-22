package org.mage.test.cards.single.msc;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * Impossible Man {2}{U} 1/4
 * Flying
 * {2}{U}: Impossible Man becomes a copy of another target permanent until end of turn, except his name is Impossible Man.
 */
public class ImpossibleManTest extends CardTestPlayerBase {

    private static final String impossibleMan = "Impossible Man";

    @Test
    public void testCopyKeepsNameUntilEndOfTurn() {
        addCard(Zone.BATTLEFIELD, playerA, impossibleMan);
        addCard(Zone.BATTLEFIELD, playerA, "Island", 3);
        addCard(Zone.BATTLEFIELD, playerB, "Colossal Dreadmaw"); // 6/6

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{2}{U}: {this} becomes", "Colossal Dreadmaw");
        checkPT("copied stats", 1, PhaseStep.BEGIN_COMBAT, playerA, impossibleMan, 6, 6);

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.UPKEEP);
        execute();

        assertPermanentCount(playerA, "Colossal Dreadmaw", 0);
        assertPowerToughness(playerA, impossibleMan, 1, 4);
    }
}
