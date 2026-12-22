package org.mage.test.cards.single.msc;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * Loki, Lord of Misrule {3}{U} 3/4
 * {U}, {T}: Choose target creature you control. Each creature you control other than the chosen creature becomes a copy
 * of that creature until end of turn, except it isn't legendary. Activate only as a sorcery.
 */
public class LokiLordOfMisruleTest extends CardTestPlayerBase {

    private static final String loki = "Loki, Lord of Misrule";

    @Test
    public void testOthersBecomeNonlegendaryCopies() {
        addCard(Zone.BATTLEFIELD, playerA, loki);
        addCard(Zone.BATTLEFIELD, playerA, "Isamaru, Hound of Konda"); // legendary 2/2
        addCard(Zone.BATTLEFIELD, playerA, "Hill Giant", 2);
        addCard(Zone.BATTLEFIELD, playerA, "Island");
        addCard(Zone.BATTLEFIELD, playerB, "Grizzly Bears");

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{U}, {T}: Choose", "Isamaru, Hound of Konda");
        // Loki and both Hill Giants are nonlegendary copies, so the legend rule does not apply
        checkPermanentCount("four Isamarus", 1, PhaseStep.BEGIN_COMBAT, playerA, "Isamaru, Hound of Konda", 4);

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.UPKEEP);
        execute();

        assertPermanentCount(playerA, loki, 1);
        assertPermanentCount(playerA, "Isamaru, Hound of Konda", 1);
        assertPermanentCount(playerA, "Hill Giant", 2);
        assertPermanentCount(playerB, "Grizzly Bears", 1);
    }
}
