package org.mage.test.cards.single.trk;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.game.permanent.Permanent;

import org.junit.Assert;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class Species8472Test extends CardTestPlayerBase {

    @Test
    public void gainsLifeForDifferentlyNamedLands() {
        addCard(Zone.HAND, playerA, "Species 8472");
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 5);
        addCard(Zone.BATTLEFIELD, playerA, "Island", 2);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Species 8472");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertLife(playerA, 20 + 2);
    }

    @Test
    public void artifactCreatureCantBlock() {
        addCard(Zone.BATTLEFIELD, playerA, "Species 8472");
        addCard(Zone.BATTLEFIELD, playerB, "Ornithopter");
        addCard(Zone.BATTLEFIELD, playerB, "Grizzly Bears");
        attack(1, playerA, "Species 8472");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.DECLARE_ATTACKERS);
        execute();

        Permanent attacker = getPermanent("Species 8472");
        Assert.assertFalse(getPermanent("Ornithopter").canBlock(attacker.getId(), currentGame));
        Assert.assertTrue(getPermanent("Grizzly Bears").canBlock(attacker.getId(), currentGame));
    }

    @Test
    public void onlyArtifactAbilitiesOfOpponentsCantTarget() {
        // {3}, {T}: Rod of Ruin deals 1 damage to any target
        addCard(Zone.BATTLEFIELD, playerA, "Species 8472");
        addCard(Zone.BATTLEFIELD, playerA, "Rod of Ruin");
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 3);
        addCard(Zone.BATTLEFIELD, playerB, "Prodigal Sorcerer");
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{3}, {T}:", "Species 8472");
        activateAbility(2, PhaseStep.PRECOMBAT_MAIN, playerB, "{T}: {this} deals 1", "Species 8472");

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.BEGIN_COMBAT);
        execute();

        assertGraveyardCount(playerA, "Species 8472", 0);
        assertDamageReceived(playerA, "Species 8472", 1);
    }

    @Test
    public void artifactAbilityOfOpponentCantTarget() {
        addCard(Zone.BATTLEFIELD, playerA, "Species 8472");
        addCard(Zone.BATTLEFIELD, playerB, "Rod of Ruin");
        addCard(Zone.BATTLEFIELD, playerB, "Forest", 3);
        activateAbility(2, PhaseStep.PRECOMBAT_MAIN, playerB, "{3}, {T}:", "Species 8472");
        setStopAt(2, PhaseStep.BEGIN_COMBAT);
        setStrictChooseMode(true);
        try {
        execute();
        Assert.fail("must not be a legal target");
        } catch (AssertionError e) {
        Assert.assertTrue(e.getMessage(), e.getMessage().contains("Can't find ability to activate command"));
        }
    }

    @Test
    public void retargetedOwnArtifactAbilityCanTargetSpecies8472() {
        // Player A controls Rod of Ruin; opponent B redirects it onto Species 8472 with Reroute.
        // Because the artifact source is controlled by Player A (not an opponent), Species 8472 is a legal target.
        addCard(Zone.BATTLEFIELD, playerA, "Species 8472");
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears");
        addCard(Zone.BATTLEFIELD, playerA, "Rod of Ruin");
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 3);
        addCard(Zone.HAND, playerB, "Reroute");
        addCard(Zone.BATTLEFIELD, playerB, "Mountain", 2);

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{3}, {T}:", "Grizzly Bears");
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerB, "Reroute", "stack ability ({3}, {T}:");
        addTarget(playerB, "Species 8472");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertDamageReceived(playerA, "Species 8472", 1);
        assertDamageReceived(playerA, "Grizzly Bears", 0);
    }

    @Test
    public void stolenPerilousMyrOwnedByPlayerACantTargetSpecies8472WhenControlledByOpponent() {
        // Player A owns Perilous Myr, Opponent B steals it with Control Magic and kills it with Lightning Bolt.
        // LKI controller is Opponent B, so its dies trigger CANNOT target Player A's Species 8472.
        addCard(Zone.BATTLEFIELD, playerA, "Species 8472");
        addCard(Zone.BATTLEFIELD, playerA, "Perilous Myr");
        addCard(Zone.HAND, playerB, "Control Magic");
        addCard(Zone.HAND, playerB, "Lightning Bolt");
        addCard(Zone.BATTLEFIELD, playerB, "Island", 4);
        addCard(Zone.BATTLEFIELD, playerB, "Mountain", 3);

        castSpell(2, PhaseStep.PRECOMBAT_MAIN, playerB, "Control Magic", "Perilous Myr");
        waitStackResolved(2, PhaseStep.PRECOMBAT_MAIN);
        castSpell(2, PhaseStep.PRECOMBAT_MAIN, playerB, "Lightning Bolt", "Perilous Myr");
        addTarget(playerB, "Species 8472");

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.BEGIN_COMBAT);
        try {
            execute();
            Assert.fail("Opponent-controlled stolen Perilous Myr dies trigger must not target Species 8472");
        } catch (AssertionError e) {
            Assert.assertTrue(e.getMessage(), e.getMessage().contains("Targets list was setup by addTarget with [Species 8472], but not used"));
        }
    }

    @Test
    public void stolenPerilousMyrOwnedByOpponentCanTargetSpecies8472WhenControlledByPlayerA() {
        // Opponent B owns Perilous Myr, Player A steals it with Control Magic and kills it with Lightning Bolt.
        // LKI controller is Player A (not an opponent), so its dies trigger CAN target Player A's Species 8472.
        addCard(Zone.BATTLEFIELD, playerA, "Species 8472");
        addCard(Zone.BATTLEFIELD, playerB, "Perilous Myr");
        addCard(Zone.HAND, playerA, "Control Magic");
        addCard(Zone.HAND, playerA, "Lightning Bolt");
        addCard(Zone.BATTLEFIELD, playerA, "Island", 4);
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 3);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Control Magic", "Perilous Myr");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Lightning Bolt", "Perilous Myr");
        addTarget(playerA, "Species 8472");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertDamageReceived(playerA, "Species 8472", 2);
    }
}
