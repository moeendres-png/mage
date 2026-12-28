package org.mage.test.cards.single.stx;

import mage.MageObjectReference;
import mage.abilities.DelayedTriggeredAbility;
import mage.abilities.effects.Effect;
import mage.cards.Card;
import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Assert;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Verifies that Semester's End keeps exiled permanents in deterministic insertion order
 * (backed by a LinkedHashSet instead of a HashSet).
 */
public class SemestersEndDeterminismTest extends CardTestPlayerBase {

    @Test
    public void testDelayedReturnSetPreservesOrder() throws Exception {
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 4);
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears");
        addCard(Zone.BATTLEFIELD, playerA, "Memnite");
        addCard(Zone.BATTLEFIELD, playerA, "Ornithopter");
        addCard(Zone.BATTLEFIELD, playerA, "Savannah Lions");
        addCard(Zone.HAND, playerA, "Semester's End");

        List<String> expected = Arrays.asList("Grizzly Bears", "Memnite", "Ornithopter", "Savannah Lions");
        castSpell(
                1,
                PhaseStep.PRECOMBAT_MAIN,
                playerA,
                "Semester's End",
                String.join("^", expected)
        );
        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertExileCount(playerA, 4);
        boolean found = false;
        for (DelayedTriggeredAbility ability : currentGame.getState().getDelayed()) {
            for (Effect effect : ability.getEffects()) {
                if (effect.getClass().getSimpleName().equals("SemestersEndReturnEffect")) {
                    Field morSetField = effect.getClass().getDeclaredField("morSet");
                    morSetField.setAccessible(true);
                    Object morSet = morSetField.get(effect);
                    Assert.assertTrue(
                            "SemestersEndReturnEffect.morSet must be a LinkedHashSet, got "
                                    + (morSet == null ? "null" : morSet.getClass().getName()),
                            morSet instanceof LinkedHashSet
                    );
                    List<String> actual = new ArrayList<>();
                    for (MageObjectReference mor : (Set<MageObjectReference>) morSet) {
                        Card card = mor.getCard(currentGame);
                        Assert.assertNotNull(card);
                        actual.add(card.getName());
                    }
                    Assert.assertEquals(expected, actual);
                    found = true;
                }
            }
        }
        Assert.assertTrue("Expected SemestersEndReturnEffect in delayed abilities", found);
    }
}
