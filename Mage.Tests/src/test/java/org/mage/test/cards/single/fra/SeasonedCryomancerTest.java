package org.mage.test.cards.single.fra;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.counters.CounterType;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * Seasoned Cryomancer {1}{U}{U} 2/2
 * When this creature enters, draw two cards, then discard two cards. When you discard one or more nonland
 * cards this way, tap up to that many target creatures and put a stun counter on each of them.
 * {3}{U}{U}, Exile this card from your graveyard: Draw two cards.
 */
public class SeasonedCryomancerTest extends CardTestPlayerBase {

    private static final String cryomancer = "Seasoned Cryomancer";

    private void prepare(String libraryCard) {
        skipInitShuffling();
        removeAllCardsFromLibrary(playerA);
        addCard(Zone.LIBRARY, playerA, libraryCard, 5);
        addCard(Zone.BATTLEFIELD, playerA, "Island", 5);
        addCard(Zone.BATTLEFIELD, playerB, "Grizzly Bears");
        addCard(Zone.BATTLEFIELD, playerB, "Hill Giant");
    }

    @Test
    public void testTwoNonlandsStunTwo() {
        prepare("Lightning Bolt");
        addCard(Zone.HAND, playerA, cryomancer);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, cryomancer);
        addTarget(playerA, "Grizzly Bears^Hill Giant");

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.PRECOMBAT_MAIN);
        execute();

        assertGraveyardCount(playerA, "Lightning Bolt", 2);
        // the stun counter is removed instead of untapping
        assertTapped("Grizzly Bears", true);
        assertTapped("Hill Giant", true);
        assertCounterCount(playerB, "Grizzly Bears", CounterType.STUN, 0);
        assertCounterCount(playerB, "Hill Giant", CounterType.STUN, 0);
    }

    @Test
    public void testLandsDoNotTrigger() {
        prepare("Swamp");
        addCard(Zone.HAND, playerA, cryomancer);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, cryomancer);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertGraveyardCount(playerA, "Swamp", 2);
        assertTapped("Grizzly Bears", false);
        assertTapped("Hill Giant", false);
    }

    @Test
    public void testGraveyardAbility() {
        prepare("Swamp");
        addCard(Zone.GRAVEYARD, playerA, cryomancer);

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{3}{U}{U}, Exile");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertExileCount(playerA, cryomancer, 1);
        assertHandCount(playerA, 2);
    }
}
