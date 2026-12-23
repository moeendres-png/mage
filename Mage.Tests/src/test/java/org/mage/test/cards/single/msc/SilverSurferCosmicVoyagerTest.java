package org.mage.test.cards.single.msc;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.mage.test.player.TestPlayer;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * Silver Surfer, Cosmic Voyager {4}{U}{U} 5/5
 * Flash, flying
 * When Silver Surfer enters, exile any number of other target permanents you control. Return those cards to the
 * battlefield under their owner's control at the beginning of the next end step. If a land enters this way, it enters tapped.
 */
public class SilverSurferCosmicVoyagerTest extends CardTestPlayerBase {

    private static final String surfer = "Silver Surfer, Cosmic Voyager";

    @Test
    public void testReturnAtEndStepOnlyLandsTapped() {
        addCard(Zone.BATTLEFIELD, playerA, "Island", 6);
        addCard(Zone.BATTLEFIELD, playerA, "Swamp");
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears");
        addCard(Zone.HAND, playerA, surfer);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, surfer);
        addTarget(playerA, "Swamp^Grizzly Bears");
        addTarget(playerA, TestPlayer.TARGET_SKIP);
        checkExileCount("exiled land", 1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Swamp", 1);
        checkExileCount("exiled creature", 1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Grizzly Bears", 1);

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.UPKEEP);
        execute();

        assertPermanentCount(playerA, "Swamp", 1);
        assertPermanentCount(playerA, "Grizzly Bears", 1);
        assertTapped("Swamp", true);
        assertTapped("Grizzly Bears", false);
    }

    @Test
    public void testNoTargets() {
        addCard(Zone.BATTLEFIELD, playerA, "Island", 6);
        addCard(Zone.HAND, playerA, surfer);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, surfer);
        addTarget(playerA, TestPlayer.TARGET_SKIP);

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.UPKEEP);
        execute();

        assertPermanentCount(playerA, surfer, 1);
        assertPermanentCount(playerA, "Island", 6);
    }

    @Test
    public void testDoubleFacedLandsReturnTapped() {
        addCard(Zone.BATTLEFIELD, playerA, "Island", 6);
        addCard(Zone.BATTLEFIELD, playerA, "Branchloft Pathway"); // modal
        addCard(Zone.BATTLEFIELD, playerA, "Westvale Abbey"); // transforming
        addCard(Zone.BATTLEFIELD, playerA, "Delver of Secrets");
        addCard(Zone.HAND, playerA, surfer);

        setChoice(playerA, false); // Delver: do not reveal
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, surfer);
        addTarget(playerA, "Branchloft Pathway^Westvale Abbey^Delver of Secrets");
        addTarget(playerA, TestPlayer.TARGET_SKIP);

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.UPKEEP);
        execute();

        assertTapped("Branchloft Pathway", true);
        assertTapped("Westvale Abbey", true);
        assertTapped("Delver of Secrets", false);
    }
}
