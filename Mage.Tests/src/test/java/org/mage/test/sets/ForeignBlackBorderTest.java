package org.mage.test.sets;

import mage.cards.Card;
import mage.cards.ExpansionSet;
import mage.cards.Sets;
import mage.cards.repository.CardScanner;
import mage.constants.Rarity;
import mage.constants.SetType;
import org.junit.Test;
import org.mage.test.serverside.base.MageTestPlayerBase;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class ForeignBlackBorderTest extends MageTestPlayerBase {

    // MTGJSON v5.3.0+20261213 {code}.json cards, omitting only the listed unsupported
    // rares. UTF-8 lines "number|name|rarity\n" sorted lexically, names de-accented
    // to XMage spelling, basic lands mapped to LAND, remaining rarities uppercase.
    @Test
    public void revisedPrintings() throws Exception {
        check("FBB", "Foreign Black Border", "3ED", ExpansionSet.buildDate(1994, 4, 11), 302,
                "2188c8cf1e87b124137cca1a7996a5cd0481696540f557ffe8fce6133453d2fb", "65", "81", "97", "100", "103");
    }

    @Test
    public void fourthPrintings() throws Exception {
        check("4BB", "Fourth Edition Foreign Black Border", "4ED", ExpansionSet.buildDate(1995, 4, 1), 373,
                "dc0b2f881a6f3cce0e603232d8aa78c3edf50a24983587a590c46f99dad83c99", "83", "102", "225", "267", "303");
    }

    @Test
    public void fourthEditionAlternateRareIsNotShared() {
        ExpansionSet set = Sets.findSet("4BB");
        List<ExpansionSet.SetCardInfo> foreign = set.findCardInfoByClass(mage.cards.e.ElHajjaj.class);
        assertEquals(1, foreign.size());
        ExpansionSet.SetCardInfo only = foreign.get(0);
        assertEquals("134", only.getCardNumber());
        assertTrue(only.isRetroFrame());
        assertFalse(only.getGraphicInfo().getUsesVariousArt());

        // The parent must still have both variants and retain its art selection.
        List<ExpansionSet.SetCardInfo> original = set.getParentSet().findCardInfoByClass(mage.cards.e.ElHajjaj.class);
        assertEquals(2, original.size());
        assertTrue(original.stream().allMatch(card -> card.getGraphicInfo().getUsesVariousArt()));
        assertTrue(original.stream().anyMatch(card -> "134+".equals(card.getCardNumber())));
    }

    private void check(String code, String name, String parent, java.util.Date date, int count,
                       String digest, String... missing) throws Exception {
        ExpansionSet set = Sets.findSet(code);
        assertNotNull(code, set);
        assertEquals(name, set.getName());
        assertEquals(SetType.CORE, set.getSetType());
        assertEquals(date, set.getReleaseDate());
        assertSame(Sets.findSet(parent), set.getParentSet());
        assertTrue(set.hasBoosters());
        assertTrue(set.hasBasicLands());
        Set<String> numbers = new HashSet<>();
        List<String> rows = new ArrayList<>();
        for (ExpansionSet.SetCardInfo card : set.getSetCardInfo()) {
            assertTrue(numbers.add(card.getCardNumber()));
            rows.add(card.getCardNumber() + "|" + card.getName() + "|" + card.getRarity().name() + "\n");
        }
        assertEquals(count, numbers.size());
        for (String absent : missing) {
            assertFalse(numbers.contains(absent));
        }
        Collections.sort(rows);
        StringBuilder actual = new StringBuilder();
        byte[] bytes = MessageDigest.getInstance("SHA-256").digest(String.join("", rows).getBytes(StandardCharsets.UTF_8));
        for (byte b : bytes) {
            actual.append(String.format("%02x", b & 255));
        }
        assertEquals(digest, actual.toString());

        // Test a real generated pack, not only the hasBoosters flag. Neither
        // parent set printings nor dummy cards may fill unsupported slots.
        CardScanner.scan();
        for (int i = 0; i < 8; i++) {
            List<Card> pack = set.createBooster();
            assertEquals(15, pack.size());
            for (Card card : pack) {
                assertEquals(code, card.getExpansionSetCode());
                assertTrue(numbers.contains(card.getCardNumber()));
            }
            assertEquals(11, pack.stream().filter(c -> c.getRarity() == Rarity.COMMON).count());
            assertEquals(3, pack.stream().filter(c -> c.getRarity() == Rarity.UNCOMMON).count());
            assertEquals(1, pack.stream().filter(c -> c.getRarity() == Rarity.RARE).count());
        }
    }
}
