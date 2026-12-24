package org.mage.test.combat;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.game.permanent.Permanent;
import org.junit.Assert;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * When a declaration leaves a "must be blocked if able" attacker unblocked, the engine picks one of
 * the possible blockers. The pick has to follow the battlefield, not the random ids of the
 * permanents, otherwise the same seed plays different games.
 */
public class RequiredBlockerOrderTest extends CardTestPlayerBase {

    private static final String[] BLOCKERS = {
            "Grizzly Bears", "Silvercoat Lion", "Hill Giant", "Goblin Piker",
            "Pillarfield Ox", "Coral Merfolk", "Walking Corpse", "Runeclaw Bear"
    };

    private void assertFirstOnTheBattlefieldBlocks(String[] blockers) {
        // Gaea's Protector must be blocked if able.
        addCard(Zone.BATTLEFIELD, playerA, "Gaea's Protector");
        for (String blocker : blockers) {
            addCard(Zone.BATTLEFIELD, playerB, blocker);
        }

        attack(1, playerA, "Gaea's Protector", playerB);

        setStopAt(1, PhaseStep.DECLARE_BLOCKERS);
        execute();

        for (int i = 0; i < blockers.length; i++) {
            Permanent blocker = getPermanent(blockers[i], playerB);
            Assert.assertEquals(blockers[i] + " blocking", i == 0 ? 1 : 0, blocker.getBlocking());
        }
    }

    @Test
    public void test_FirstPossibleBlockerIsTaken() {
        assertFirstOnTheBattlefieldBlocks(BLOCKERS);
    }

    @Test
    public void test_FirstPossibleBlockerIsTaken_OtherOrder() {
        String[] reversed = new String[BLOCKERS.length];
        for (int i = 0; i < reversed.length; i++) {
            reversed[i] = BLOCKERS[BLOCKERS.length - 1 - i];
        }
        assertFirstOnTheBattlefieldBlocks(reversed);
    }
}
