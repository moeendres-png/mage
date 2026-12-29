package org.mage.test.cards.single.moc;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

public class EverythingComesToDustTest extends CardTestPlayerBase {

    /*
     * Everything Comes to Dust {7}{W}{W}{W}
     * Sorcery
     *
     * Convoke
     * Exile all creatures except those that share a creature type with a creature that convoked this spell,
     * all artifacts, and all enchantments.
     */
    private static final String dust = "Everything Comes to Dust";

    @Test
    public void test_ConvokedCreatureSparesItsTypes() {
        addCard(Zone.HAND, playerA, dust, 1);
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 9);
        addCard(Zone.BATTLEFIELD, playerA, "Elite Vanguard", 1); // Human Soldier
        addCard(Zone.BATTLEFIELD, playerB, "Glory Seeker", 1); // Human Soldier
        addCard(Zone.BATTLEFIELD, playerB, "Grizzly Bears", 1);
        addCard(Zone.BATTLEFIELD, playerB, "Mind Stone", 1);

        // use special action to pay (need disabled auto-payment and prepared mana pool)
        disableManaAutoPayment(playerA);
        activateManaAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Add {W}", 9);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, dust);
        setChoice(playerA, "White", 9);
        setChoice(playerA, "Convoke");
        addTarget(playerA, "Elite Vanguard");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertTapped("Elite Vanguard", true);
        assertPermanentCount(playerA, "Elite Vanguard", 1);
        assertPermanentCount(playerB, "Glory Seeker", 1);
        assertExileCount(playerB, "Grizzly Bears", 1);
        assertExileCount(playerB, "Mind Stone", 1);
    }
}
