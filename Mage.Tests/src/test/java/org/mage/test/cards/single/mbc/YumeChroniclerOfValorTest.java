package org.mage.test.cards.single.mbc;

import mage.constants.PhaseStep;
import mage.constants.Zone;

import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author commander-lab
 */
public class YumeChroniclerOfValorTest extends CardTestPlayerBase {

    @Test
    public void helperDraws() {
        addCard(Zone.BATTLEFIELD, playerA, "Yume, Chronicler of Valor");
        addCard(Zone.HAND, playerA, "Hill Giant"); // {3}{R}
        addCard(Zone.HAND, playerA, "Gray Ogre"); // {2}{R}
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 2);
        addCard(Zone.BATTLEFIELD, playerB, "Forest", 2);
        checkPlayableAbility("with help", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Cast Hill Giant", true);
        disableManaAutoPayment(playerA);
        activateManaAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Add {R}", 2);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Hill Giant");
        setChoice(playerA, "Red", 2);
        setChoice(playerA, "Assist");
        addTarget(playerA, playerB);
        setChoice(playerB, "X=2");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        checkHandCount("A draws", 1, PhaseStep.PRECOMBAT_MAIN, playerA, 2);
        checkHandCount("B draws", 1, PhaseStep.PRECOMBAT_MAIN, playerB, 1);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertPermanentCount(playerA, "Hill Giant", 1);
        assertTappedCount("Forest", true, 2);
    }

    @Test
    public void onlyFirstSpellAndOnlyOwnTurn() {
        addCard(Zone.BATTLEFIELD, playerA, "Yume, Chronicler of Valor");
        addCard(Zone.HAND, playerA, "Memnite");
        addCard(Zone.HAND, playerA, "Gray Ogre"); // {2}{R}
        addCard(Zone.HAND, playerA, "Fists of the Anvil"); // {1}{R} instant
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 1);
        addCard(Zone.BATTLEFIELD, playerB, "Forest", 2);
        checkPlayableAbility("first", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Cast Gray Ogre", true);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Memnite", true);
        checkPlayableAbility("second", 1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Cast Gray Ogre", false);
        checkPlayableAbility("other turn", 2, PhaseStep.PRECOMBAT_MAIN, playerA, "Cast Fists of the Anvil", false);

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.BEGIN_COMBAT);
        execute();

        assertHandCount(playerB, 1); // draw step only
        assertHandCount(playerA, 2);
    }
}
