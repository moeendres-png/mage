package org.mage.test.cards.single.hob;

import mage.abilities.keyword.HexproofAbility;
import mage.constants.PhaseStep;
import mage.constants.Zone;

import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class OldFatSpiderCantSeeMeTest extends CardTestPlayerBase {

    @Test
    public void hexproofPreventionAndCards() {
        addCard(Zone.HAND, playerA, "Old Fat Spider Can't See Me");
        addCard(Zone.BATTLEFIELD, playerA, "Island", 3);
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears");
        addCard(Zone.BATTLEFIELD, playerB, "Hill Giant");
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Old Fat Spider Can't See Me");
        addTarget(playerA, "Grizzly Bears");
        checkAbility("hexproof", 6, PhaseStep.UPKEEP, playerA, "Grizzly Bears", HexproofAbility.class, true);
        // II
        addTarget(playerA, "Hill Giant");
        attack(4, playerB, "Hill Giant");
        // III on turn 5, IV on turn 7
        attack(8, playerB, "Hill Giant");

        setStrictChooseMode(true);
        setStopAt(8, PhaseStep.END_COMBAT);
        execute();

        assertLife(playerA, 20 - 3); // prevented on turn 4, saga is gone on turn 8
        assertGraveyardCount(playerA, "Old Fat Spider Can't See Me", 1);
        assertAbility(playerA, "Grizzly Bears", HexproofAbility.getInstance(), false);
        assertHandCount(playerA, 3 + 2); // draw steps of turns 3, 5, 7 and two chapters
    }
}
