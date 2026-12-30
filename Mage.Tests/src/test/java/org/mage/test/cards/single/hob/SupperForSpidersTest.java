package org.mage.test.cards.single.hob;

import mage.constants.CardType;
import mage.constants.PhaseStep;
import mage.constants.SubType;
import mage.constants.Zone;

import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class SupperForSpidersTest extends CardTestPlayerBase {

    @Test
    public void foodArtifacts() {
        addCard(Zone.HAND, playerA, "Supper for Spiders");
        addCard(Zone.HAND, playerA, "Lightning Bolt");
        addCard(Zone.HAND, playerA, "Murder");
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 10);
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 2); // one can pay the generic mana of Murder
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears");
        addCard(Zone.BATTLEFIELD, playerA, "Soul Warden"); // life for other creatures
        addCard(Zone.BATTLEFIELD, playerB, "Serra Angel");
        addCard(Zone.BATTLEFIELD, playerB, "Authority of the Consuls"); // creatures of opponents enter tapped
        addCard(Zone.GRAVEYARD, playerB, "Hill Giant"); // not from battlefield
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Murder", "Serra Angel");
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Lightning Bolt", "Grizzly Bears");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Supper for Spiders");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        checkType("artifact", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Serra Angel", CardType.ARTIFACT, true);
        checkType("no creature", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Serra Angel", CardType.CREATURE, false);
        checkSubType("food", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Serra Angel", SubType.FOOD, true);
        checkSubType("no angel", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Serra Angel", SubType.ANGEL, false);
        checkLife("no creature entered", 1, PhaseStep.PRECOMBAT_MAIN, playerA, 20);
        checkPermanentTapped("untapped", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Serra Angel", false, 1);
        activateAbility(1, PhaseStep.POSTCOMBAT_MAIN, playerA, "{2}, {T}, Sacrifice");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertLife(playerA, 20 + 3);
        assertGraveyardCount(playerB, "Serra Angel", 1);
        assertGraveyardCount(playerB, "Hill Giant", 1);
        assertGraveyardCount(playerA, "Grizzly Bears", 1);
    }

    @Test
    public void newObjectIsNormalAgain() {
        addCard(Zone.HAND, playerA, "Supper for Spiders");
        addCard(Zone.HAND, playerA, "Murder");
        addCard(Zone.HAND, playerA, "Boomerang");
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 5);
        addCard(Zone.BATTLEFIELD, playerA, "Underground Sea", 6);
        addCard(Zone.BATTLEFIELD, playerB, "Serra Angel");
        addCard(Zone.BATTLEFIELD, playerB, "Plains", 5);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Murder", "Serra Angel");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Supper for Spiders");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Boomerang", "Serra Angel");
        castSpell(2, PhaseStep.PRECOMBAT_MAIN, playerB, "Serra Angel");

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.BEGIN_COMBAT);
        execute();

        assertType("Serra Angel", CardType.CREATURE, true);
        assertType("Serra Angel", CardType.ARTIFACT, false);
    }
}
