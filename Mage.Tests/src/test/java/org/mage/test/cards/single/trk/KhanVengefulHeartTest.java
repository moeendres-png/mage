package org.mage.test.cards.single.trk;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * Khan, Vengeful Heart {2}{B}{B} 5/3
 * When Khan enters, you may sacrifice another creature or artifact. If you do, draw two cards.
 * You may cast this card from exile.
 */
public class KhanVengefulHeartTest extends CardTestPlayerBase {

    private static final String khan = "Khan, Vengeful Heart";

    @Test
    public void testSacrificeToDraw() {
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 4);
        addCard(Zone.BATTLEFIELD, playerA, "Mox Ruby");
        addCard(Zone.HAND, playerA, khan);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, khan);
        setChoice(playerA, true);
        setChoice(playerA, "Mox Ruby");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertGraveyardCount(playerA, "Mox Ruby", 1);
        assertHandCount(playerA, 2);
    }

    @Test
    public void testCastFromExile() {
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 4);
        addCard(Zone.EXILED, playerA, khan);
        addCard(Zone.EXILED, playerB, khan);
        addCard(Zone.BATTLEFIELD, playerB, "Swamp", 4);

        checkPlayableAbility("own turn", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Cast Khan", true);
        checkPlayableAbility("no flash", 1, PhaseStep.PRECOMBAT_MAIN, playerB, "Cast Khan", false);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, khan);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertPermanentCount(playerA, khan, 1);
        assertExileCount(playerA, khan, 0);
        assertExileCount(playerB, khan, 1);
    }

    @Test
    public void testNotCastableFromGraveyard() {
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 4);
        addCard(Zone.GRAVEYARD, playerA, khan);

        checkPlayableAbility("graveyard", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Cast Khan", false);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertGraveyardCount(playerA, khan, 1);
    }
}
