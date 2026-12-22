package org.mage.test.cards.single.trk;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * Quark, Humble Proprietor {2}{R} 1/2
 * You can't sacrifice Treasure tokens.
 * At the beginning of each upkeep, create a Treasure token.
 */
public class QuarkHumbleProprietorTest extends CardTestPlayerBase {

    private static final String quark = "Quark, Humble Proprietor";

    @Test
    public void testTreasureEachUpkeepAndNoSacrifice() {
        addCard(Zone.BATTLEFIELD, playerA, quark);

        checkPlayableAbility("Treasure can't be sacrificed", 2, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}, Sacrifice", false);

        setStrictChooseMode(true);
        setStopAt(3, PhaseStep.DRAW);
        execute();

        assertPermanentCount(playerA, "Treasure Token", 3); // one in each upkeep
    }

    @Test
    public void testTreasureUsableAfterQuarkLeaves() {
        addCard(Zone.BATTLEFIELD, playerA, quark);
        addCard(Zone.BATTLEFIELD, playerA, "Mountain");
        addCard(Zone.HAND, playerA, "Lightning Bolt", 2);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Lightning Bolt", quark);
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        setChoice(playerA, "Red"); // mana of the Treasure
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Lightning Bolt", playerB);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertGraveyardCount(playerA, quark, 1);
        assertPermanentCount(playerA, "Treasure Token", 0);
        assertLife(playerB, 20 - 3);
    }

    @Test
    public void testOpponentsTreasuresAreNotAffected() {
        addCard(Zone.BATTLEFIELD, playerA, quark);
        addCard(Zone.BATTLEFIELD, playerB, "Mountain", 1);
        addCard(Zone.BATTLEFIELD, playerB, "Swamp", 1);
        addCard(Zone.HAND, playerB, "Deadly Dispute"); // additional cost: sacrifice an artifact or creature
        addCard(Zone.BATTLEFIELD, playerB, "Prosperous Thief"); // no Treasure yet, a legal other choice
        addCard(Zone.BATTLEFIELD, playerB, "Swamp", 1);

        castSpell(2, PhaseStep.PRECOMBAT_MAIN, playerB, "Deadly Dispute");
        setChoice(playerB, "Prosperous Thief");

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.BEGIN_COMBAT);
        execute();

        assertPermanentCount(playerB, "Treasure Token", 1);
        checkTreasureOfOpponent();
    }

    private void checkTreasureOfOpponent() {
        org.junit.Assert.assertTrue(currentGame.getBattlefield().getAllActivePermanents(playerB.getId()).stream()
                .filter(p -> p.getName().equals("Treasure Token"))
                .allMatch(p -> p.canBeSacrificed()));
        org.junit.Assert.assertTrue(currentGame.getBattlefield().getAllActivePermanents(playerA.getId()).stream()
                .filter(p -> p.getName().equals("Treasure Token"))
                .noneMatch(p -> p.canBeSacrificed()));
    }
}
