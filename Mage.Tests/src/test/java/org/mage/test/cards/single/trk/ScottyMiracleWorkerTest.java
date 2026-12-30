package org.mage.test.cards.single.trk;

import mage.constants.PhaseStep;
import mage.constants.Zone;

import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class ScottyMiracleWorkerTest extends CardTestPlayerBase {

    @Test
    public void castWithAnotherCreature() {
        addCard(Zone.BATTLEFIELD, playerA, "Scotty, Miracle Worker");
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears");
        addCard(Zone.BATTLEFIELD, playerA, "Mountain");
        addCard(Zone.GRAVEYARD, playerA, "Lightning Bolt");
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Beam me up {R}", playerB);
        setChoice(playerA, "Grizzly Bears");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertLife(playerB, 20 - 3);
        assertHandCount(playerA, "Grizzly Bears", 1);
        assertExileCount(playerA, "Lightning Bolt", 1);
        assertTappedCount("Mountain", true, 1);
    }

    @Test
    public void notWithScottyAlone() {
        addCard(Zone.BATTLEFIELD, playerA, "Scotty, Miracle Worker");
        addCard(Zone.BATTLEFIELD, playerA, "Island", 5);
        addCard(Zone.BATTLEFIELD, playerA, "Mountain");
        addCard(Zone.GRAVEYARD, playerA, "Lightning Bolt");
        addCard(Zone.GRAVEYARD, playerA, "Energize"); // has its own beam me up
        addCard(Zone.BATTLEFIELD, playerB, "Grizzly Bears");
        checkPlayableAbility("granted", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Beam me up {R}", false);
        checkPlayableAbility("own ability", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Beam me up {3}{U}", true);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

    }

    @Test
    public void onlyInOwnMainPhase() {
        addCard(Zone.BATTLEFIELD, playerA, "Scotty, Miracle Worker");
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears");
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 5);
        addCard(Zone.GRAVEYARD, playerA, "Lightning Bolt");
        addCard(Zone.GRAVEYARD, playerA, "Hill Giant");
        checkPlayableAbility("upkeep", 1, PhaseStep.UPKEEP, playerA, "Beam me up", false);
        checkPlayableAbility("main", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Beam me up {R}", true);
        checkPlayableAbility("creature card", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Beam me up {3}{R}", false);
        checkPlayableAbility("combat", 1, PhaseStep.BEGIN_COMBAT, playerA, "Beam me up", false);
        checkPlayableAbility("second main", 1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Beam me up {R}", true);
        checkPlayableAbility("other turn", 2, PhaseStep.PRECOMBAT_MAIN, playerA, "Beam me up", false);

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.BEGIN_COMBAT);
        execute();

    }

    @Test
    public void splitCard() {
        addCard(Zone.BATTLEFIELD, playerA, "Scotty, Miracle Worker");
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears");
        addCard(Zone.BATTLEFIELD, playerA, "Volcanic Island", 2);
        addCard(Zone.GRAVEYARD, playerA, "Fire // Ice");
        addCard(Zone.BATTLEFIELD, playerB, "Hill Giant");
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Beam me up {1}{U}", "Hill Giant");
        setChoice(playerA, "Grizzly Bears");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertTapped("Hill Giant", true);
        assertHandCount(playerA, 1 + 1);
        assertExileCount(playerA, "Fire // Ice", 1);
    }
}
