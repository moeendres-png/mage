package org.mage.test.cards.abilities.activated;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Assert;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * The shards of Mirrodin: "{3}, {T} or {U}, {T}: ...". A cost that can't be paid is not offered (CR 118.3, 602.2b).
 */
public class ShardCostsTest extends CardTestPlayerBase {

    private static final String[][] SHARDS = {
            {"Crystal Shard", "{U}", "Island"},
            {"Granite Shard", "{R}", "Mountain"},
            {"Heartwood Shard", "{G}", "Forest"},
            {"Pearl Shard", "{W}", "Plains"},
            {"Skeleton Shard", "{B}", "Swamp"}
    };

    private void check(String[] shard, String land, int lands, boolean generic, boolean colored) throws Exception {
        addCard(Zone.BATTLEFIELD, playerA, shard[0]);
        addCard(Zone.BATTLEFIELD, playerB, "Grizzly Bears");
        addCard(Zone.GRAVEYARD, playerA, "Ornithopter"); // artifact creature card
        if (lands > 0) {
            addCard(Zone.BATTLEFIELD, playerA, land, lands);
        }
        checkPlayableAbility(shard[0] + " {3}", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "{3}, {T}", generic);
        checkPlayableAbility(shard[0] + ' ' + shard[1], 1, PhaseStep.PRECOMBAT_MAIN, playerA, shard[1] + ", {T}", colored);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();
    }

    private void checkAll(boolean ownLand, int lands, boolean generic, boolean colored) throws Exception {
        for (String[] shard : SHARDS) {
            reset();
            check(shard, ownLand ? shard[2] : "Wastes", lands, generic, colored);
        }
    }

    @Test
    public void test_NoMana() throws Exception {
        checkAll(true, 0, false, false);
    }

    @Test
    public void test_OneOfTheColor() throws Exception {
        checkAll(true, 1, false, true);
    }

    @Test
    public void test_ThreeColorless() throws Exception {
        checkAll(false, 3, true, false);
    }

    @Test
    public void test_ThreeOfTheColor() throws Exception {
        checkAll(true, 3, true, true);
    }

    @Test
    public void test_CrystalShardReturnsForOneBlue() throws Exception {
        addCard(Zone.BATTLEFIELD, playerA, "Crystal Shard");
        addCard(Zone.BATTLEFIELD, playerA, "Island");
        addCard(Zone.BATTLEFIELD, playerB, "Grizzly Bears");

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{U}, {T}", "Grizzly Bears");
        setChoice(playerB, false); // no {1}
        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertHandCount(playerB, "Grizzly Bears", 1);
        assertTapped("Crystal Shard", true);
    }

    @Test
    public void test_RulesTextIsOneAbility() throws Exception {
        for (String[] shard : SHARDS) {
            reset();
            addCard(Zone.BATTLEFIELD, playerA, shard[0]);
            setStopAt(1, PhaseStep.UPKEEP);
            execute();
            Assert.assertEquals(1, getPermanent(shard[0]).getRules(currentGame).size());
            Assert.assertTrue(getPermanent(shard[0]).getRules(currentGame).get(0),
                    getPermanent(shard[0]).getRules(currentGame).get(0).startsWith("{3}, {T} or " + shard[1] + ", {T}: "));
        }
    }
}
