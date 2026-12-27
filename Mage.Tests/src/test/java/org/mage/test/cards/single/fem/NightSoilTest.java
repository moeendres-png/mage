package org.mage.test.cards.single.fem;

import mage.abilities.Ability;
import mage.cards.Card;
import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.game.permanent.Permanent;
import mage.target.Target;
import org.junit.Assert;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

import java.util.UUID;

/**
 * Night Soil {G}{G} Enchantment
 * {1}, Exile two creature cards from a single graveyard: Create a 1/1 green Saproling creature token.
 */
public class NightSoilTest extends CardTestPlayerBase {

    private static final String SOIL = "Night Soil";
    private static final String ABILITY = "{1}, Exile two creature cards";

    private void soil() {
        addCard(Zone.BATTLEFIELD, playerA, SOIL);
        addCard(Zone.BATTLEFIELD, playerA, "Forest");
    }

    @Test
    public void test_TwoFromOneGraveyard() {
        soil();
        addCard(Zone.GRAVEYARD, playerB, "Grizzly Bears");
        addCard(Zone.GRAVEYARD, playerB, "Hill Giant");

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, ABILITY);
        setChoice(playerA, "Grizzly Bears");
        setChoice(playerA, "Hill Giant");
        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();

        assertPermanentCount(playerA, "Saproling Token", 1);
        assertGraveyardCount(playerB, 0);
        assertExileCount(playerB, 2);
    }

    /** One creature card in each graveyard: the cost can't be paid (CR 118.3). */
    @Test
    public void test_OneInEachGraveyardIsNotEnough() {
        soil();
        addCard(Zone.GRAVEYARD, playerA, "Grizzly Bears");
        addCard(Zone.GRAVEYARD, playerB, "Hill Giant");

        checkPlayableAbility("two graveyards", 1, PhaseStep.PRECOMBAT_MAIN, playerA, ABILITY, false);
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();
    }

    /** After the first card only cards of the same graveyard are left to choose from. */
    @Test
    public void test_TheSecondCardComesFromTheSameGraveyard() {
        soil();
        addCard(Zone.GRAVEYARD, playerA, "Grizzly Bears");
        addCard(Zone.GRAVEYARD, playerA, "Silvercoat Lion");
        addCard(Zone.GRAVEYARD, playerB, "Hill Giant");
        addCard(Zone.GRAVEYARD, playerB, "Goblin Piker");

        runCode("choose", 1, PhaseStep.PRECOMBAT_MAIN, playerA, (info, player, game) -> {
            Permanent soil = game.getBattlefield().getAllActivePermanents(player.getId()).stream()
                    .filter(permanent -> permanent.getName().equals(SOIL))
                    .findFirst()
                    .get();
            Ability ability = soil.getAbilities(game).getActivatedAbilities(Zone.BATTLEFIELD).get(0);
            Target target = ability.getCosts().get(0).getTargets().get(0).copy();
            Assert.assertEquals("any graveyard first", 4, target.possibleTargets(player.getId(), ability, game).size());
            Card bears = player.getGraveyard().getCards(game).iterator().next();
            target.add(bears.getId(), game);
            for (UUID id : target.possibleTargets(player.getId(), ability, game)) {
                Assert.assertEquals("same graveyard", player.getId(), game.getOwnerId(id));
            }
        });
        setStopAt(1, PhaseStep.BEGIN_COMBAT);
        execute();
    }
}
