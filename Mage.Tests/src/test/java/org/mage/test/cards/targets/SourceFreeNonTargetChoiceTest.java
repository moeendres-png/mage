package org.mage.test.cards.targets;

import mage.constants.CardType;
import mage.constants.PhaseStep;
import mage.constants.TargetController;
import mage.constants.Zone;
import mage.filter.FilterPermanent;
import mage.filter.FilterPlayer;
import mage.filter.common.FilterPermanentOrPlayer;
import mage.filter.common.FilterPermanentOrPlayerWithCounter;
import mage.target.common.TargetPermanentOrPlayer;
import org.junit.Assert;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

import java.util.Collections;
import java.util.UUID;

public class SourceFreeNonTargetChoiceTest extends CardTestPlayerBase {

    @Test
    public void onlyOneOpponentCannotFillTwoSlots() {
        runCode("do not count the controller as an opponent", 1, PhaseStep.PRECOMBAT_MAIN, playerA, (info, player, game) -> {
            UUID actor = playerA.getId();
            FilterPermanent none = new FilterPermanent();
            none.add(CardType.CONSPIRACY.getPredicate());
            FilterPlayer opponents = new FilterPlayer("opponents");
            opponents.add(TargetController.OPPONENT.getPlayerPredicate());
            FilterPermanentOrPlayer filter = new FilterPermanentOrPlayer("opponents", none, opponents);
            TargetPermanentOrPlayer two = new TargetPermanentOrPlayer(2, 2, filter, true);
            Assert.assertEquals(Collections.singleton(playerB.getId()), two.possibleTargets(actor, null, game));
            Assert.assertTrue(new TargetPermanentOrPlayer(1, 1, filter, true).canChoose(actor, game));
            Assert.assertFalse(two.canChoose(actor, game));
        });
        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();
    }

    @Test
    public void noCountersCannotFillOneSlot() {
        runCode("no object or player has a counter", 1, PhaseStep.PRECOMBAT_MAIN, playerA, (info, player, game) -> {
            UUID actor = playerA.getId();
            TargetPermanentOrPlayer one = new TargetPermanentOrPlayer(1, 1, new FilterPermanentOrPlayerWithCounter(), true);
            Assert.assertTrue(one.possibleTargets(actor, null, game).isEmpty());
            Assert.assertFalse(one.canChoose(actor, game));
        });
        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();
    }

    @Test
    public void onePoisonedPlayerFillsOneSlot() {
        addCard(Zone.HAND, playerA, "Prologue to Phyresis");
        addCard(Zone.BATTLEFIELD, playerA, "Island", 2);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Prologue to Phyresis");
        runCode("a player has a poison counter", 1, PhaseStep.BEGIN_COMBAT, playerA, (info, player, game) -> {
            UUID actor = playerA.getId();
            TargetPermanentOrPlayer one = new TargetPermanentOrPlayer(1, 1, new FilterPermanentOrPlayerWithCounter(), true);
            Assert.assertEquals(Collections.singleton(playerB.getId()), one.possibleTargets(actor, null, game));
            Assert.assertTrue(one.canChoose(actor, game));
        });
        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_COMBAT);
        execute();
    }
}
