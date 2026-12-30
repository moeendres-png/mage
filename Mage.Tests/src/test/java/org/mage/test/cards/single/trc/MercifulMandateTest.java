package org.mage.test.cards.single.trc;

import mage.constants.PhaseStep;
import mage.constants.Zone;

import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class MercifulMandateTest extends CardTestPlayerBase {

    @Test
    public void endsCombatPhase() {
        addCard(Zone.HAND, playerA, "Merciful Mandate");
        addCard(Zone.HAND, playerA, "Sign in Blood");
        addCard(Zone.BATTLEFIELD, playerA, "Scrubland", 4);
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears");
        addCard(Zone.BATTLEFIELD, playerB, "Mountain");
        addCard(Zone.HAND, playerB, "Lightning Bolt");
        attack(1, playerA, "Grizzly Bears");
        castSpell(1, PhaseStep.DECLARE_ATTACKERS, playerB, "Lightning Bolt", playerA);
        castSpell(1, PhaseStep.DECLARE_ATTACKERS, playerA, "Merciful Mandate", null, "Lightning Bolt");
        setChoice(playerA, true);
        castSpell(1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Sign in Blood", playerA);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertLife(playerA, 20 - 2);
        assertLife(playerB, 20);
        assertExileCount(playerA, "Merciful Mandate", 1);
        assertExileCount(playerB, "Lightning Bolt", 1);
        assertTapped("Grizzly Bears", false);
    }

    @Test
    public void noEndOfCombatStep() {
        // Wall of Junk: When this creature blocks, return it to its owner's hand at end of combat
        addCard(Zone.HAND, playerA, "Merciful Mandate");
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 2);
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears");
        addCard(Zone.BATTLEFIELD, playerB, "Wall of Junk");
        attack(1, playerA, "Grizzly Bears");
        block(1, playerB, "Wall of Junk", "Grizzly Bears");
        castSpell(1, PhaseStep.DECLARE_BLOCKERS, playerA, "Merciful Mandate");
        setChoice(playerA, true);
        checkStackSize("no end of combat step", 1, PhaseStep.POSTCOMBAT_MAIN, playerA, 0);

        setStrictChooseMode(true);
        setStopAt(3, PhaseStep.UPKEEP);
        execute();

        assertPermanentCount(playerB, "Wall of Junk", 1);
    }

    @Test
    public void onlyUntapOutsideOfCombat() {
        addCard(Zone.HAND, playerA, "Merciful Mandate");
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 2);
        addCard(Zone.BATTLEFIELD, playerA, "Llanowar Elves");
        activateManaAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Add {G}");
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Merciful Mandate");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertTapped("Llanowar Elves", false);
        assertGraveyardCount(playerA, "Merciful Mandate", 1);
    }
}
