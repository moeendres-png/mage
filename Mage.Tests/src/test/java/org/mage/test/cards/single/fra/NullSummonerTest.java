package org.mage.test.cards.single.fra;

import mage.constants.PhaseStep;
import mage.constants.Zone;

import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class NullSummonerTest extends CardTestPlayerBase {

    @Test
    public void castExiledCardWithThreshold() {
        addCard(Zone.HAND, playerA, "Null Summoner");
        addCard(Zone.BATTLEFIELD, playerA, "Underground Sea", 6);
        addCard(Zone.GRAVEYARD, playerA, "Island", 7);
        addCard(Zone.HAND, playerB, "Grizzly Bears");
        addCard(Zone.HAND, playerB, "Mountain");
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Null Summoner");
        addTarget(playerA, playerB);
        setChoice(playerA, "Grizzly Bears");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Grizzly Bears");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertPermanentCount(playerA, "Grizzly Bears", 1);
        assertHandCount(playerB, "Mountain", 1);
    }

    @Test
    public void noThresholdNoCast() {
        addCard(Zone.HAND, playerA, "Null Summoner");
        addCard(Zone.BATTLEFIELD, playerA, "Underground Sea", 6);
        addCard(Zone.GRAVEYARD, playerA, "Island", 6);
        addCard(Zone.HAND, playerB, "Grizzly Bears");
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Null Summoner");
        addTarget(playerA, playerB);
        setChoice(playerA, "Grizzly Bears");
        checkPlayableAbility("no threshold", 1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Cast Grizzly Bears", false);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertExileCount(playerB, "Grizzly Bears", 1);
    }

    @Test
    public void noTriggerIfNotCast() {
        addCard(Zone.HAND, playerA, "Reanimate");
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 1);
        addCard(Zone.GRAVEYARD, playerA, "Null Summoner", 1);
        addCard(Zone.HAND, playerB, "Grizzly Bears");
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Reanimate", "Null Summoner");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertPermanentCount(playerA, "Null Summoner", 1);
        assertHandCount(playerB, "Grizzly Bears", 1);
    }
}
