package org.mage.test.cards.single.clb;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.counters.CounterType;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * Alaundo the Seer {2}{G}{U} 3/5
 * {T}: Draw a card, then exile a card from your hand and put a number of time counters on it equal to its mana value.
 * It gains "When the last time counter is removed from this card, if it's exiled, you may cast it without paying its mana
 * cost. If you cast a creature spell this way, it gains haste until end of turn." Then remove a time counter from each
 * other card you own in exile.
 */
public class AlaundoTheSeerTest extends CardTestPlayerBase {

    private static final String alaundo = "Alaundo the Seer";

    private void prepare() {
        skipInitShuffling();
        removeAllCardsFromLibrary(playerA);
        addCard(Zone.LIBRARY, playerA, "Swamp", 10);
        addCard(Zone.BATTLEFIELD, playerA, alaundo);
    }

    @Test
    public void testCreatureIsCastWithHasteWhenLastCounterIsRemoved() {
        prepare();
        addCard(Zone.HAND, playerA, "Grizzly Bears"); // mana value 2
        addCard(Zone.HAND, playerA, "Swamp", 2);

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Draw a card");
        setChoice(playerA, "Grizzly Bears");
        checkExileCount("exiled", 1, PhaseStep.BEGIN_COMBAT, playerA, "Grizzly Bears", 1);

        activateAbility(3, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Draw a card");
        setChoice(playerA, "Swamp");
        checkExileCount("one counter left", 3, PhaseStep.BEGIN_COMBAT, playerA, "Grizzly Bears", 1);

        activateAbility(5, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Draw a card");
        setChoice(playerA, "Swamp");
        setChoice(playerA, true); // cast it
        attack(5, playerA, "Grizzly Bears");

        setStrictChooseMode(true);
        setStopAt(5, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Grizzly Bears", 1);
        assertExileCount(playerA, "Grizzly Bears", 0);
        assertExileCount(playerA, "Swamp", 2); // no counters, never cast
        assertLife(playerB, 20 - 2);
    }

    @Test
    public void testNewlyExiledCardKeepsItsCountersAndSuspendedCardLosesOne() {
        prepare();
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 1);
        addCard(Zone.HAND, playerA, "Rift Bolt"); // suspend 1 -- {R}
        addCard(Zone.HAND, playerA, "Hill Giant"); // mana value 4

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Suspend");
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Draw a card");
        setChoice(playerA, "Hill Giant");
        setChoice(playerA, true); // cast Rift Bolt from exile
        addTarget(playerA, playerB);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertCounterOnExiledCardCount("Hill Giant", CounterType.TIME, 4);
        assertGraveyardCount(playerA, "Rift Bolt", 1);
        assertLife(playerB, 20 - 3);
    }

    @Test
    public void testTransformingCardIsCastWithHaste() {
        prepare();
        addCard(Zone.HAND, playerA, "Delver of Secrets"); // mana value 1
        addCard(Zone.HAND, playerA, "Swamp");

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Draw a card");
        setChoice(playerA, "Delver of Secrets");
        checkExileCount("exiled", 1, PhaseStep.BEGIN_COMBAT, playerA, "Delver of Secrets", 1);

        activateAbility(3, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Draw a card");
        setChoice(playerA, "Swamp");
        setChoice(playerA, true); // cast it
        attack(3, playerA, "Delver of Secrets");

        setStrictChooseMode(true);
        setStopAt(3, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Delver of Secrets", 1);
        assertExileCount(playerA, "Delver of Secrets", 0);
        assertLife(playerB, 20 - 1);
    }

    @Test
    public void testModalDoubleFacedCardIsCastWithHaste() {
        prepare();
        addCard(Zone.HAND, playerA, "Kazandu Mammoth"); // mana value 3, back face is a land
        addCard(Zone.HAND, playerA, "Swamp", 3);

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Draw a card");
        setChoice(playerA, "Kazandu Mammoth");
        for (int turn = 3; turn <= 7; turn += 2) {
            checkExileCount("counters left " + turn, turn, PhaseStep.UPKEEP, playerA, "Kazandu Mammoth", 1);
            activateAbility(turn, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Draw a card");
            setChoice(playerA, "Swamp");
        }
        setChoice(playerA, true); // cast it
        attack(7, playerA, "Kazandu Mammoth");

        setStrictChooseMode(true);
        setStopAt(7, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Kazandu Mammoth", 1);
        assertLife(playerB, 20 - 3);
    }
}
