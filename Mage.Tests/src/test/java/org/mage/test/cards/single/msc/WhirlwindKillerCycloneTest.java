package org.mage.test.cards.single.msc;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.game.permanent.Permanent;

import org.junit.Assert;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class WhirlwindKillerCycloneTest extends CardTestPlayerBase {

    @Test
    public void blockerCantBlock() {
        addCard(Zone.HAND, playerA, "Whirlwind, Killer Cyclone");
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 3);
        addCard(Zone.BATTLEFIELD, playerB, "Hill Giant");
        addCard(Zone.BATTLEFIELD, playerB, "Grizzly Bears");
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Whirlwind, Killer Cyclone");
        attack(1, playerA, "Whirlwind, Killer Cyclone");
        addTarget(playerA, "Hill Giant");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.DECLARE_ATTACKERS);
        execute();

        Permanent attacker = getPermanent("Whirlwind, Killer Cyclone");
        Assert.assertFalse(getPermanent("Hill Giant").canBlock(attacker.getId(), currentGame));
        Assert.assertTrue(getPermanent("Grizzly Bears").canBlock(attacker.getId(), currentGame));
    }

    @Test
    public void noTriggerForOldCreature() {
        addCard(Zone.BATTLEFIELD, playerA, "Whirlwind, Killer Cyclone");
        addCard(Zone.BATTLEFIELD, playerB, "Hill Giant");
        attack(3, playerA, "Whirlwind, Killer Cyclone");
        block(3, playerB, "Hill Giant", "Whirlwind, Killer Cyclone");

        setStrictChooseMode(true);
        setStopAt(3, PhaseStep.END_COMBAT);
        execute();

        assertGraveyardCount(playerA, "Whirlwind, Killer Cyclone", 1);
    }
}
