package org.mage.test.cards.single.mbc;

import mage.cards.decks.Deck;
import mage.cards.repository.CardRepository;
import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.counters.CounterType;
import mage.deck.Commander;
import mage.game.permanent.Permanent;
import org.junit.Assert;
import org.junit.Test;
import org.mage.test.player.TestPlayer;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author xmage-fork
 */
public class VenserVisionaryTravelerTest extends CardTestPlayerBase {

    /*
    Venser, Visionary Traveler {3}{W}{U} loyalty 4
    Each nontoken creature you control that wasn't cast from your hand enters with two additional +1/+1 counters on it.
    +1: Exile up to one other target permanent you control. At the beginning of the next end step,
    return that card to the battlefield under its owner's control.
    −2: For each opponent, return up to one target nonland permanent that player controls to its owner's hand.
    Venser, Visionary Traveler can be your commander.
    */
    private static final String venser = "Venser, Visionary Traveler";
    private static final String bears = "Grizzly Bears";
    private static final String giant = "Hill Giant";

    @Test
    public void testCastFromHandGetsNoCounters() {
        addCard(Zone.BATTLEFIELD, playerA, venser);
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 2);
        addCard(Zone.HAND, playerA, bears);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, bears);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertCounterCount(playerA, bears, CounterType.P1P1, 0);
    }

    @Test
    public void testReanimatedCreatureGetsCounters() {
        addCard(Zone.BATTLEFIELD, playerA, venser);
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 4);
        addCard(Zone.HAND, playerA, "Zombify");
        addCard(Zone.GRAVEYARD, playerA, bears);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Zombify", bears);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertCounterCount(playerA, bears, CounterType.P1P1, 2);
        assertPowerToughness(playerA, bears, 4, 4);
    }

    @Test
    public void testCastFromGraveyardGetsCounters() {
        addCard(Zone.BATTLEFIELD, playerA, venser);
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 2);
        // You may cast Gravecrawler from your graveyard as long as you control a Zombie.
        addCard(Zone.GRAVEYARD, playerA, "Gravecrawler");
        addCard(Zone.BATTLEFIELD, playerA, "Walking Corpse");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Gravecrawler");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertCounterCount(playerA, "Gravecrawler", CounterType.P1P1, 2);
    }

    @Test
    public void testPutFromHandWithoutCastingGetsCounters() {
        addCard(Zone.BATTLEFIELD, playerA, venser);
        // {G}, {T}: You may put a creature card from your hand onto the battlefield.
        addCard(Zone.BATTLEFIELD, playerA, "Elvish Piper");
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 1);
        addCard(Zone.HAND, playerA, bears);

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{G}, {T}: You may put");
        setChoice(playerA, true);
        setChoice(playerA, bears);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertCounterCount(playerA, bears, CounterType.P1P1, 2);
    }

    @Test
    public void testTokensAndNoncreaturesAndOpponentsGetNoCounters() {
        addCard(Zone.BATTLEFIELD, playerA, venser);
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 3);
        addCard(Zone.HAND, playerA, "Raise the Alarm");
        addCard(Zone.BATTLEFIELD, playerB, "Swamp", 4);
        addCard(Zone.HAND, playerB, "Zombify");
        addCard(Zone.GRAVEYARD, playerB, bears);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Raise the Alarm");
        castSpell(2, PhaseStep.PRECOMBAT_MAIN, playerB, "Zombify", bears);

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.BEGIN_COMBAT);
        execute();

        assertPowerToughness(playerA, "Soldier Token", 1, 1);
        assertCounterCount(playerB, bears, CounterType.P1P1, 0);
    }

    @Test
    public void testOwnCardTakenByOpponentGetsNoCounters() {
        addCard(Zone.BATTLEFIELD, playerA, venser);
        addCard(Zone.GRAVEYARD, playerA, bears);
        addCard(Zone.BATTLEFIELD, playerB, "Swamp", 1);
        addCard(Zone.HAND, playerB, "Reanimate"); // puts A's card onto the battlefield under B's control

        castSpell(2, PhaseStep.PRECOMBAT_MAIN, playerB, "Reanimate", bears);

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.BEGIN_COMBAT);
        execute();

        assertPermanentCount(playerB, bears, 1);
        assertCounterCount(playerB, bears, CounterType.P1P1, 0);
    }

    @Test
    public void testOpponentsCardUnderYourControlGetsCounters() {
        addCard(Zone.BATTLEFIELD, playerA, venser);
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 1);
        addCard(Zone.HAND, playerA, "Reanimate");
        addCard(Zone.GRAVEYARD, playerB, bears);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Reanimate", bears);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertCounterCount(playerA, bears, CounterType.P1P1, 2);
    }

    @Test
    public void testPlusOneReturnsAtNextEndStepWithCounters() {
        addCard(Zone.BATTLEFIELD, playerA, venser);
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 2);
        addCard(Zone.HAND, playerA, bears);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, bears, true);
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "+1: Exile", bears);
        checkExileCount("exiled", 1, PhaseStep.BEGIN_COMBAT, playerA, bears, 1);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.CLEANUP);
        execute();

        assertCounterCount(playerA, venser, CounterType.LOYALTY, 5);
        assertCounterCount(playerA, bears, CounterType.P1P1, 2); // returned, not cast
    }

    @Test
    public void testPlusOneTokenDoesNotReturnAndStolenReturnsToOwner() {
        addCard(Zone.BATTLEFIELD, playerA, venser);
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 3);
        addCard(Zone.HAND, playerA, "Act of Treason");
        addCard(Zone.BATTLEFIELD, playerB, giant);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Act of Treason", giant, true);
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "+1: Exile", giant);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.CLEANUP);
        execute();

        assertPermanentCount(playerB, giant, 1);
        assertPermanentCount(playerA, giant, 0);
        assertCounterCount(playerB, giant, CounterType.P1P1, 0);
    }

    @Test
    public void testPlusOneNoTarget() {
        addCard(Zone.BATTLEFIELD, playerA, venser);

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "+1: Exile");
        addTarget(playerA, TestPlayer.TARGET_SKIP);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertCounterCount(playerA, venser, CounterType.LOYALTY, 5);
        assertPermanentCount(playerA, venser, 1);
    }

    private void assertFaceDownCounters(int count) {
        Permanent faceDown = currentGame
                .getBattlefield()
                .getAllActivePermanents(playerA.getId())
                .stream()
                .filter(permanent -> permanent.isFaceDown(currentGame))
                .findFirst()
                .orElseThrow(() -> new AssertionError("no face-down permanent"));
        Assert.assertEquals(count, faceDown.getCounters(currentGame).getCount(CounterType.P1P1));
    }

    @Test
    public void testManifestedCreatureGetsCounters() {
        addCard(Zone.BATTLEFIELD, playerA, venser);
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 2);
        addCard(Zone.HAND, playerA, "Soul Summons"); // manifest the top card of your library

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Soul Summons");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertFaceDownCounters(2);
    }

    @Test
    public void testMorphCastFromHandGetsNoCounters() {
        addCard(Zone.BATTLEFIELD, playerA, venser);
        addCard(Zone.BATTLEFIELD, playerA, "Island", 3);
        addCard(Zone.HAND, playerA, "Willbender");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Willbender using Morph");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertFaceDownCounters(0);
    }

    @Test
    public void testCopyOfCreatureSpellBecomesTokenWithoutCounters() {
        addCard(Zone.BATTLEFIELD, playerA, venser);
        addCard(Zone.BATTLEFIELD, playerA, "Tropical Island", 4);
        addCard(Zone.HAND, playerA, bears);
        addCard(Zone.HAND, playerA, "Double Major"); // copy target creature spell you control

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, bears);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Double Major", bears, bears);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertPermanentCount(playerA, bears, 2);
        currentGame.getBattlefield().getAllActivePermanents(playerA.getId()).forEach(permanent ->
                Assert.assertEquals(0, permanent.getCounters(currentGame).getCount(CounterType.P1P1)));
    }

    @Test
    public void testAdventurerCastFromHandGetsNoCounters() {
        addCard(Zone.BATTLEFIELD, playerA, venser);
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 3);
        addCard(Zone.HAND, playerA, "Bonecrusher Giant");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Bonecrusher Giant");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertCounterCount(playerA, "Bonecrusher Giant", CounterType.P1P1, 0);
    }

    @Test
    public void testAdventurerCastFromExileGetsCounters() {
        addCard(Zone.BATTLEFIELD, playerA, venser);
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 5);
        addCard(Zone.HAND, playerA, "Bonecrusher Giant");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Stomp", playerB);
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Bonecrusher Giant");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertCounterCount(playerA, "Bonecrusher Giant", CounterType.P1P1, 2);
    }

    @Test
    public void testCanBeYourCommander() {
        Deck deck = new Deck();
        for (int i = 0; i < 50; i++) {
            deck.getCards().add(CardRepository.instance.findCard("Plains").createCard());
        }
        for (int i = 0; i < 49; i++) {
            deck.getCards().add(CardRepository.instance.findCard("Island").createCard());
        }
        deck.getSideboard().add(CardRepository.instance.findCard(venser).createCard());
        Commander validator = new Commander();
        Assert.assertTrue(validator.getErrorsListInfo(), validator.validate(deck));
    }
}
