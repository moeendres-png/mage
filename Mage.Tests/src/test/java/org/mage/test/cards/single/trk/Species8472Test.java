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
    public void tokenCopyWithoutAbilitiesCanBeTargetedByOpponentArtifactAbility() {
        addCard(Zone.BATTLEFIELD, playerA, "Species 8472");
        addCard(Zone.HAND, playerA, "Cackling Counterpart"); // {1}{U}{U}: Create a token copy of target creature you control
        addCard(Zone.BATTLEFIELD, playerA, "Island", 3);
        addCard(Zone.BATTLEFIELD, playerB, "Rod of Ruin");
        addCard(Zone.HAND, playerB, "Dress Down"); // {1}{U}: Creatures lose all abilities
        addCard(Zone.BATTLEFIELD, playerB, "Island", 5);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Cackling Counterpart", "Species 8472");
        // On turn 2, Dress Down strips all creature abilities (including the token copy's protection),
        // so opponent's Rod of Ruin can now target the Species 8472 token.
        castSpell(2, PhaseStep.PRECOMBAT_MAIN, playerB, "Dress Down");
        waitStackResolved(2, PhaseStep.PRECOMBAT_MAIN);
        activateAbility(2, PhaseStep.PRECOMBAT_MAIN, playerB, "{3}, {T}:", "Species 8472");

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.BEGIN_COMBAT);
        execute();

        int damaged = 0;
        for (Permanent p : currentGame.getBattlefield().getAllActivePermanents(playerA.getId())) {
            if (p.getName().equals("Species 8472") && p.getDamage() == 1) {
                damaged++;
            }
        }
        Assert.assertEquals("One Species 8472 should have taken 1 damage under Dress Down", 1, damaged);
    }
}
