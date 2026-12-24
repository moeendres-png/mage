package org.mage.test.combat;

import mage.abilities.TriggeredAbilityImpl;
import mage.abilities.effects.common.GainLifeEffect;
import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.game.Game;
import mage.game.events.GameEvent;
import mage.game.permanent.Permanent;
import org.junit.Assert;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * When a declaration leaves a "must be blocked if able" attacker unblocked, the engine picks one of
 * the possible blockers. The pick has to follow the battlefield, not the random ids of the
 * permanents, otherwise the same seed plays different games.
 */
public class RequiredBlockerOrderTest extends CardTestPlayerBase {

    private static final String[] BLOCKERS = {
            "Grizzly Bears", "Silvercoat Lion", "Hill Giant", "Goblin Piker",
            "Pillarfield Ox", "Coral Merfolk", "Walking Corpse", "Runeclaw Bear"
    };

    /**
     * Combat damage to several blockers is dealt at once, but its events come one after another.
     * They follow the order of the blockers.
     */
    @Test
    public void test_DamageEventsFollowTheBlockers() {
        String[] blockers = {
                "Memnite", "Ornithopter of Paradise", "Llanowar Elves", "Elvish Mystic", "Fugitive Wizard", "Raging Goblin"
        };
        Set<String> damaged = new LinkedHashSet<>();
        addCustomCardWithAbility("damage recorder", playerA, new DamageRecorderAbility(damaged));
        addCard(Zone.BATTLEFIELD, playerA, "Craw Wurm"); // 6/4
        for (String blocker : blockers) {
            addCard(Zone.BATTLEFIELD, playerB, blocker);
        }

        attack(1, playerA, "Craw Wurm", playerB);
        for (String blocker : blockers) {
            block(1, playerB, blocker, "Craw Wurm");
        }

        setStopAt(1, PhaseStep.END_COMBAT);
        execute();

        List<String> expected = Arrays.stream(blockers).filter(damaged::contains).collect(Collectors.toList());
        Assert.assertTrue("several blockers dealt damage, got " + damaged, damaged.size() >= 4);
        Assert.assertEquals(expected, new ArrayList<>(damaged));
    }

    private void assertFirstOnTheBattlefieldBlocks(String[] blockers) {
        // Gaea's Protector must be blocked if able.
        addCard(Zone.BATTLEFIELD, playerA, "Gaea's Protector");
        for (String blocker : blockers) {
            addCard(Zone.BATTLEFIELD, playerB, blocker);
        }

        attack(1, playerA, "Gaea's Protector", playerB);

        setStopAt(1, PhaseStep.DECLARE_BLOCKERS);
        execute();

        for (int i = 0; i < blockers.length; i++) {
            Permanent blocker = getPermanent(blockers[i], playerB);
            Assert.assertEquals(blockers[i] + " blocking", i == 0 ? 1 : 0, blocker.getBlocking());
        }
    }

    @Test
    public void test_FirstPossibleBlockerIsTaken() {
        assertFirstOnTheBattlefieldBlocks(BLOCKERS);
    }

    @Test
    public void test_FirstPossibleBlockerIsTaken_OtherOrder() {
        String[] reversed = new String[BLOCKERS.length];
        for (int i = 0; i < reversed.length; i++) {
            reversed[i] = BLOCKERS[BLOCKERS.length - 1 - i];
        }
        assertFirstOnTheBattlefieldBlocks(reversed);
    }
}

class DamageRecorderAbility extends TriggeredAbilityImpl {

    private final Set<String> damaged;

    DamageRecorderAbility(Set<String> damaged) {
        super(Zone.BATTLEFIELD, new GainLifeEffect(1));
        this.damaged = damaged;
    }

    private DamageRecorderAbility(final DamageRecorderAbility ability) {
        super(ability);
        this.damaged = ability.damaged;
    }

    @Override
    public DamageRecorderAbility copy() {
        return new DamageRecorderAbility(this);
    }

    @Override
    public boolean checkEventType(GameEvent event, Game game) {
        return event.getType() == GameEvent.EventType.DAMAGED_PERMANENT;
    }

    @Override
    public boolean checkTrigger(GameEvent event, Game game) {
        Permanent permanent = game.getPermanent(event.getTargetId());
        if (permanent != null && !permanent.getName().equals("Craw Wurm")) {
            damaged.add(permanent.getName());
        }
        return false;
    }
}
