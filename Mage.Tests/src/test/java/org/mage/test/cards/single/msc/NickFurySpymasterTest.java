package org.mage.test.cards.single.msc;

import mage.abilities.keyword.IndestructibleAbility;
import mage.constants.PhaseStep;
import mage.constants.Zone;

import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class NickFurySpymasterTest extends CardTestPlayerBase {

    @Test
    public void drawAndPutAttacker() {
        addCard(Zone.BATTLEFIELD, playerA, "Nick Fury, Spymaster");
        addCard(Zone.BATTLEFIELD, playerA, "Llanowar Elves");
        addCard(Zone.HAND, playerA, "Hill Giant"); // mana value 4
        addCard(Zone.HAND, playerA, "Grizzly Bears");
        attack(1, playerA, "Llanowar Elves");
        setChoice(playerA, "Grizzly Bears");
        checkAbility("indestructible", 1, PhaseStep.DECLARE_BLOCKERS, playerA, "Grizzly Bears", IndestructibleAbility.class, true);

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.UPKEEP);
        execute();

        assertLife(playerB, 20 - 1 - 2);
        assertTapped("Grizzly Bears", true);
        assertHandCount(playerA, 2);
        assertAbility(playerA, "Grizzly Bears", IndestructibleAbility.getInstance(), false);
    }
}
