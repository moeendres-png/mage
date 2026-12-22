package org.mage.test.cards.single.trk;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.mage.test.player.TestPlayer;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * Genesis Device {2}{G} Legendary Artifact
 * When Genesis Device enters, search your library for a basic land card or Planet card, put it onto the battlefield tapped, then shuffle.
 * {3}{G}{G}, {T}, Sacrifice Genesis Device: Sacrifice any number of lands you control, then search your library for up to that
 * many land cards, put them onto the battlefield tapped, then shuffle. Activate only as a sorcery.
 */
public class GenesisDeviceTest extends CardTestPlayerBase {

    private static final String device = "Genesis Device";

    @Test
    public void testEntersSearch() {
        removeAllCardsFromLibrary(playerA);
        addCard(Zone.LIBRARY, playerA, "Susur Secundi, Void Altar"); // Planet
        addCard(Zone.LIBRARY, playerA, "Command Tower");
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 3);
        addCard(Zone.HAND, playerA, device);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, device);
        addTarget(playerA, "Susur Secundi, Void Altar");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertPermanentCount(playerA, "Susur Secundi, Void Altar", 1);
        assertTapped("Susur Secundi, Void Altar", true);
        assertLibraryCount(playerA, "Command Tower", 1);
    }

    @Test
    public void testSacrificeLandsAndSearch() {
        removeAllCardsFromLibrary(playerA);
        addCard(Zone.LIBRARY, playerA, "Command Tower");
        addCard(Zone.LIBRARY, playerA, "Swamp", 2);
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 5);
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 2);
        addCard(Zone.BATTLEFIELD, playerA, device);

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{3}{G}{G}, {T}, Sacrifice");
        setChoice(playerA, "Mountain^Mountain"); // sacrifice
        setChoice(playerA, TestPlayer.CHOICE_SKIP);
        addTarget(playerA, "Command Tower^Swamp");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertGraveyardCount(playerA, device, 1);
        assertGraveyardCount(playerA, "Mountain", 2);
        assertPermanentCount(playerA, "Command Tower", 1);
        assertPermanentCount(playerA, "Swamp", 1);
        assertTapped("Command Tower", true);
        assertTapped("Swamp", true);
        assertLibraryCount(playerA, "Swamp", 1);
    }
}
