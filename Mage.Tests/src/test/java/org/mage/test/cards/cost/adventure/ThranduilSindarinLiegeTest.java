package org.mage.test.cards.cost.adventure;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.player.TestPlayer;
import org.mage.test.serverside.base.CardTestPlayerBase;

public class ThranduilSindarinLiegeTest extends CardTestPlayerBase {

    private static final String CREATURE = "Thranduil, Sindarin Liege";
    private static final String SPELL = "Silvan Rally";

    @Test
    public void millFourTakeTwoAndCastFromExile() {
        skipInitShuffling();
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 7);
        addCard(Zone.HAND, playerA, CREATURE);
        addCard(Zone.GRAVEYARD, playerA, "Wastes");
        addCard(Zone.LIBRARY, playerA, "Mountain");
        addCard(Zone.LIBRARY, playerA, "Island");
        addCard(Zone.LIBRARY, playerA, "Swamp");
        addCard(Zone.LIBRARY, playerA, "Grizzly Bears");
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, SPELL, true);
        setChoice(playerA, "Island^Swamp");
        checkPlayableAbility("cannot repeat the Adventure", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Cast " + SPELL, false);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, CREATURE, true);
        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();
        assertHandCount(playerA, 2);
        assertHandCount(playerA, "Island", 1);
        assertHandCount(playerA, "Swamp", 1);
        assertGraveyardCount(playerA, 3);
        assertGraveyardCount(playerA, "Mountain", 1);
        assertGraveyardCount(playerA, "Wastes", 1);
        assertGraveyardCount(playerA, "Grizzly Bears", 1);
        assertPermanentCount(playerA, CREATURE, 1);
        assertExileCount(playerA, CREATURE, 0);
    }

    @Test
    public void noLandsStillGoesOnAdventure() {
        skipInitShuffling();
        addCard(Zone.BATTLEFIELD, playerA, "Island", 3);
        addCard(Zone.HAND, playerA, CREATURE);
        addCard(Zone.LIBRARY, playerA, "Grizzly Bears", 4);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, SPELL);
        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();
        assertHandCount(playerA, 0);
        assertGraveyardCount(playerA, "Grizzly Bears", 4);
        assertExileCount(playerA, CREATURE, 1);
    }

    @Test
    public void directCastRetainsLandfallAndOtherElvesBuff() {
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 4);
        addCard(Zone.HAND, playerA, CREATURE);
        addCard(Zone.HAND, playerA, "Island");
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, CREATURE, true);
        playLand(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Island");
        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();
        assertPermanentCount(playerA, "Elf Token", 1);
        assertPowerToughness(playerA, "Elf Token", 2, 2);
        assertPowerToughness(playerA, CREATURE, 2, 3);
    }

    @Test
    public void mayDeclineEveryLand() {
        skipInitShuffling();
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 3);
        addCard(Zone.HAND, playerA, CREATURE);
        addCard(Zone.LIBRARY, playerA, "Island", 4);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, SPELL);
        setChoice(playerA, TestPlayer.CHOICE_SKIP);
        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();
        assertHandCount(playerA, 0);
        assertGraveyardCount(playerA, "Island", 4);
        assertExileCount(playerA, CREATURE, 1);
    }

    @Test
    public void hiddenLibraryReplacementDoesNotOfferLands() {
        skipInitShuffling();
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 5);
        addCard(Zone.HAND, playerA, CREATURE);
        addCard(Zone.HAND, playerA, "Wheel of Sun and Moon");
        addCard(Zone.LIBRARY, playerA, "Island", 4);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Wheel of Sun and Moon", playerA);
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, SPELL);
        // No choice is scripted: offering the Islands is itself a failure.
        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();
        assertPermanentCount(playerA, "Wheel of Sun and Moon", 1);
        assertLibraryCount(playerA, "Island", 4);
        assertGraveyardCount(playerA, "Island", 0);
        assertHandCount(playerA, 0);
        assertExileCount(playerA, CREATURE, 1);
    }

    @Test
    public void publicExileReplacementStillOffersLands() {
        skipInitShuffling();
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 3);
        addCard(Zone.BATTLEFIELD, playerB, "Rest in Peace");
        addCard(Zone.HAND, playerA, CREATURE);
        addCard(Zone.LIBRARY, playerA, "Mountain");
        addCard(Zone.LIBRARY, playerA, "Island");
        addCard(Zone.LIBRARY, playerA, "Swamp");
        addCard(Zone.LIBRARY, playerA, "Grizzly Bears");
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, SPELL);
        setChoice(playerA, "Island^Swamp");
        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();
        assertHandCount(playerA, 2);
        assertHandCount(playerA, "Island", 1);
        assertHandCount(playerA, "Swamp", 1);
        assertGraveyardCount(playerA, 0);
        assertExileCount(playerA, "Mountain", 1);
        assertExileCount(playerA, "Grizzly Bears", 1);
        assertExileCount(playerA, CREATURE, 1);
    }

    @Test
    public void counteredAdventureDoesNotMillOrGrantExileCast() {
        addCard(Zone.BATTLEFIELD, playerA, "Island", 3);
        addCard(Zone.HAND, playerA, CREATURE);
        addCard(Zone.BATTLEFIELD, playerB, "Island", 2);
        addCard(Zone.HAND, playerB, "Counterspell");
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, SPELL);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerB, "Counterspell", SPELL);
        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();
        assertGraveyardCount(playerA, 1);
        assertGraveyardCount(playerA, CREATURE, 1);
        assertExileCount(playerA, CREATURE, 0);
        assertHandCount(playerA, 0);
    }
}
