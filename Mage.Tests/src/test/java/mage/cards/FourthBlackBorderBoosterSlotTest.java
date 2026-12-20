package mage.cards;

import mage.cards.e.ElHajjaj;
import mage.cards.repository.CardInfo;
import mage.constants.Rarity;
import mage.sets.FourthEditionForeignBlackBorder;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class FourthBlackBorderBoosterSlotTest {

    @Test
    public void currentAndLegacyRowsBothYieldSingleArtWithoutMutatingTheSource() {
        ExpansionSet set = FourthEditionForeignBlackBorder.getInstance();
        for (boolean legacy : new boolean[]{false, true}) {
            Card source = new ElHajjaj(null, new CardSetInfo("El-Hajjaj", "4BB", "134", Rarity.RARE,
                    legacy ? ExpansionSet.RETRO_ART_USE_VARIOUS : ExpansionSet.RETRO_ART));
            CardInfo row = new CardInfo(source);
            List<CardInfo> pool = new ArrayList<>(Collections.singletonList(row));
            List<Card> pack = new ArrayList<>();
            Card previous = new ElHajjaj(null, new CardSetInfo("El-Hajjaj", "4ED", "134+", Rarity.RARE,
                    ExpansionSet.RETRO_ART_USE_VARIOUS));
            pack.add(previous);
            set.addToBooster(pack, pool);
            assertTrue(pool.isEmpty());
            assertEquals(2, pack.size());
            assertSame(previous, pack.get(0));
            assertTrue(previous.getUsesVariousArt());
            Card drawn = pack.get(1);
            assertNotSame(source, drawn);
            assertEquals("4BB", drawn.getExpansionSetCode());
            assertEquals("134", drawn.getCardNumber());
            assertFalse(drawn.getUsesVariousArt());
            assertEquals(legacy, source.getUsesVariousArt());
            assertEquals(legacy, row.createCard().getUsesVariousArt());
        }
    }
}
