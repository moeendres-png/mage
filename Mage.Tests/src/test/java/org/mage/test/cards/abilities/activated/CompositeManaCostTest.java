package org.mage.test.cards.abilities.activated;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * A mana cost inside a combined cost isn't checked against the available mana. A cost that can't be paid is not
 * offered (CR 118.3, 602.2b).
 */
public class CompositeManaCostTest extends CardTestPlayerBase {

    private static final String SPAWN = "Infernal Spawn of Evil";
    private static final String SPAWN_COST = "{1}{B}, Reveal";

    @Test
    public void test_InfernalSpawnNeedsItsMana() {
        addCard(Zone.HAND, playerA, SPAWN);
        addCard(Zone.BATTLEFIELD, playerA, "Swamp");

        checkPlayableAbility("one mana", 1, PhaseStep.UPKEEP, playerA, SPAWN_COST, false);
        setStopAt(1, PhaseStep.PRECOMBAT_MAIN);
        execute();
    }

    @Test
    public void test_InfernalSpawnDealsDamage() {
        addCard(Zone.HAND, playerA, SPAWN);
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 2);

        activateAbility(1, PhaseStep.UPKEEP, playerA, SPAWN_COST, playerB);
        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.PRECOMBAT_MAIN);
        execute();

        assertLife(playerB, 19);
        assertHandCount(playerA, SPAWN, 1);
        assertTappedCount("Swamp", true, 2);
    }

    private void tidalControl(int life, int islands, boolean payLife, boolean payMana) {
        addCard(Zone.BATTLEFIELD, playerB, "Tidal Control"); // no upkeep of its controller in turn 1
        addCard(Zone.BATTLEFIELD, playerA, "Mountain");
        addCard(Zone.HAND, playerA, "Lightning Bolt");
        if (islands > 0) {
            addCard(Zone.BATTLEFIELD, playerA, "Island", islands);
        }
        setLife(playerA, life);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Lightning Bolt", playerB);
        checkPlayableAbility("life", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Pay 2 life", payLife);
        checkPlayableAbility("mana", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "{2}:", payMana);
    }

    @Test
    public void test_TidalControlNeedsLifeOrMana() {
        tidalControl(1, 0, false, false);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();
    }

    @Test
    public void test_TidalControlCountersForTwoMana() {
        tidalControl(1, 2, false, true);
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{2}:", "Lightning Bolt");
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertLife(playerB, 20);
        assertTappedCount("Island", true, 2);
    }

    @Test
    public void test_TidalControlCountersForTwoLife() {
        tidalControl(20, 0, true, false);
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Pay 2 life:", "Lightning Bolt");
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertLife(playerB, 20);
        assertLife(playerA, 18);
    }
}
