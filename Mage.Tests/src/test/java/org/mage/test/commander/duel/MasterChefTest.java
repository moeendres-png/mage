package org.mage.test.commander.duel;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestCommanderDuelBase;

/**
 * Master Chef: commander creatures you own enter with an additional +1/+1 counter, and other
 * creatures you control enter with an additional +1/+1 counter while a commander creature is there.
 * Lab #1093, upstream magefree/mage#12239: the commander itself got no counter when Master Chef
 * was already on the battlefield.
 */
public class MasterChefTest extends CardTestCommanderDuelBase {

    // Commander creature cast from the command zone while Master Chef is on the battlefield.
    @Test
    public void commanderEntersWithCounter() {
        addCard(Zone.BATTLEFIELD, playerA, "Master Chef");
        addCard(Zone.COMMAND, playerA, "Grizzly Bears", 1);
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 2);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Grizzly Bears");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertPermanentCount(playerA, "Grizzly Bears", 1);
        assertPowerToughness(playerA, "Grizzly Bears", 3, 3);
    }

    // Control: with the commander already out, another creature gets the counter (the clause that worked).
    @Test
    public void otherCreatureEntersWithCounterWhenCommanderIsOut() {
        addCard(Zone.BATTLEFIELD, playerA, "Master Chef");
        addCard(Zone.COMMAND, playerA, "Grizzly Bears", 1);
        addCard(Zone.HAND, playerA, "Runeclaw Bear", 1);
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 4);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Grizzly Bears");
        castSpell(1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Runeclaw Bear");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertPowerToughness(playerA, "Grizzly Bears", 3, 3);
        assertPowerToughness(playerA, "Runeclaw Bear", 3, 3);
    }

    // Control: no commander creature on the battlefield, so a plain creature gets no counter.
    @Test
    public void nonCommanderCreatureGetsNoCounter() {
        addCard(Zone.BATTLEFIELD, playerA, "Master Chef");
        addCard(Zone.COMMAND, playerA, "Grizzly Bears", 1);
        addCard(Zone.HAND, playerA, "Runeclaw Bear", 1);
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 2);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Runeclaw Bear");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertPowerToughness(playerA, "Runeclaw Bear", 2, 2);
    }
}
