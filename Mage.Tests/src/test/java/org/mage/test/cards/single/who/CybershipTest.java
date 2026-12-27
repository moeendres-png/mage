package org.mage.test.cards.single.who;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.player.TestPlayer;
import org.mage.test.serverside.base.CardTestPlayerBase;
import org.junit.Assert;
import java.util.Arrays;

/**
 * Cybership {6} artifact -- Vehicle 8/8
 * Flying
 * Whenever this Vehicle deals combat damage to a player, put the top two cards of that player's library onto the
 * battlefield face down under your control. They're 2/2 Cyberman artifact creatures.
 * Crew 4
 */
public class CybershipTest extends CardTestPlayerBase {

    private static final String ship = "Cybership";

    @Test
    public void testCombatDamagePutsTheTopTwoCardsOntoTheBattlefieldAsCybermen() {
        removeAllCardsFromLibrary(playerB);
        skipInitShuffling();
        addCard(Zone.LIBRARY, playerB, "Mountain", 5);
        addCard(Zone.LIBRARY, playerB, "Island"); // second from the top
        addCard(Zone.LIBRARY, playerB, "Grizzly Bears"); // top
        addCard(Zone.BATTLEFIELD, playerA, ship);
        addCard(Zone.BATTLEFIELD, playerA, "Craw Wurm"); // power 6 crews it

        activateAbility(1, PhaseStep.BEGIN_COMBAT, playerA, "Crew 4");
        setChoice(playerA, "Craw Wurm");
        attack(1, playerA, ship);
        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_COMBAT);
        execute();

        assertLife(playerB, 20 - 8);
        CybermanAssert.assertCybermen(currentGame, playerA, 2); // Grizzly Bears and Island, even the land
        assertLibraryCount(playerB, 5);
    }

    @Test
    public void testNoTriggerWithoutCombatDamage() {
        removeAllCardsFromLibrary(playerB);
        skipInitShuffling();
        addCard(Zone.LIBRARY, playerB, "Mountain", 5);
        addCard(Zone.BATTLEFIELD, playerA, ship);
        addCard(Zone.BATTLEFIELD, playerA, "Craw Wurm");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_COMBAT);
        execute();

        CybermanAssert.assertCybermen(currentGame, playerA, 0);
        assertLibraryCount(playerB, 5);
    }

    /**
     * The same seed has to give the same game: the order follows the cards, not a hash set.
     */
    @Test
    public void testTheCybermenEnterInTheOrderOfTheLibrary() {
        String[] creatures = { // from the top, two for each of five attacks
                "Grizzly Bears", "Silvercoat Lion", "Hill Giant", "Goblin Piker", "Pillarfield Ox",
                "Coral Merfolk", "Walking Corpse", "Runeclaw Bear", "Raging Goblin", "Fugitive Wizard"
        };
        removeAllCardsFromLibrary(playerB);
        skipInitShuffling();
        setLife(playerB, 100);
        addCard(Zone.LIBRARY, playerB, "Mountain", 5);
        for (int i = creatures.length - 1; i >= 0; i -= 2) {
            addCard(Zone.LIBRARY, playerB, creatures[i]);
            addCard(Zone.LIBRARY, playerB, creatures[i - 1]);
            if (i > 1) {
                addCard(Zone.LIBRARY, playerB, "Mountain"); // drawn before the next attack
            }
        }
        addCard(Zone.BATTLEFIELD, playerA, ship);
        addCard(Zone.BATTLEFIELD, playerA, "Craw Wurm");

        for (int turn = 1; turn <= 9; turn += 2) {
            activateAbility(turn, PhaseStep.BEGIN_COMBAT, playerA, "Crew 4");
            setChoice(playerA, "Craw Wurm");
            if (turn > 1) {
                setChoice(playerA, TestPlayer.CHOICE_SKIP); // the Cybermen could crew, too
            }
            attack(turn, playerA, ship);
        }
        setStrictChooseMode(true);
        setStopAt(9, PhaseStep.END_COMBAT);
        execute();

        Assert.assertEquals(Arrays.asList(creatures), CybermanAssert.cardNames(currentGame, playerA));
    }
}
