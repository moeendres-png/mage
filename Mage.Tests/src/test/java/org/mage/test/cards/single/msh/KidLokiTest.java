package org.mage.test.cards.single.msh;

import mage.abilities.keyword.HexproofAbility;
import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.counters.CounterType;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * Kid Loki {U} 1/1
 * Each creature you control that you've put one or more +1/+1 counters on this turn has hexproof.
 * Whenever you draw your second card each turn, put a +1/+1 counter on Kid Loki.
 */
public class KidLokiTest extends CardTestPlayerBase {

    private static final String kidLoki = "Kid Loki";

    @Test
    public void testSecondDrawAddsCounterAndHexproofForTheTurn() {
        addCard(Zone.BATTLEFIELD, playerA, kidLoki);
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears");
        addCard(Zone.BATTLEFIELD, playerA, "Island", 3);
        addCard(Zone.HAND, playerA, "Divination"); // draw two cards

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Divination");
        checkAbility("hexproof this turn", 1, PhaseStep.BEGIN_COMBAT, playerA, kidLoki, HexproofAbility.class, true);
        checkAbility("no counter, no hexproof", 1, PhaseStep.BEGIN_COMBAT, playerA, "Grizzly Bears", HexproofAbility.class, false);

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.PRECOMBAT_MAIN);
        execute();

        assertCounterCount(playerA, kidLoki, CounterType.P1P1, 1);
        assertAbility(playerA, kidLoki, HexproofAbility.getInstance(), false);
    }

    @Test
    public void testEntersWithCountersAndOpponentsCounters() {
        addCard(Zone.BATTLEFIELD, playerA, kidLoki);
        addCard(Zone.BATTLEFIELD, playerA, "Hill Giant");
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 3);
        addCard(Zone.HAND, playerA, "Servant of the Scale"); // enters with a +1/+1 counter
        addCard(Zone.HAND, playerB, "Battlegrowth"); // put a +1/+1 counter on target creature
        addCard(Zone.BATTLEFIELD, playerB, "Forest", 1);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Servant of the Scale");
        castSpell(1, PhaseStep.BEGIN_COMBAT, playerB, "Battlegrowth", "Hill Giant");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_COMBAT);
        execute();

        assertCounterCount(playerA, "Servant of the Scale", CounterType.P1P1, 1);
        assertAbility(playerA, "Servant of the Scale", HexproofAbility.getInstance(), true);
        assertCounterCount(playerA, "Hill Giant", CounterType.P1P1, 1);
        assertAbility(playerA, "Hill Giant", HexproofAbility.getInstance(), false); // an opponent put it
    }
}
