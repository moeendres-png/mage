package mage.sets;

import mage.cards.Card;
import mage.cards.ExpansionSet.SetCardInfo;
import mage.constants.Rarity;
import mage.constants.SubType;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.Assert.*;

public class StarTrekPlayBoosterTest {

    @Test
    public void registryChangesRequireSheetReconciliation() throws Exception {
        // Pin ALL registered rows, including excluded collector printings. Recompute the
        // source intersection before updating these hashes. Row order is immaterial.
        assertEquals("34f5589ee660c46fbd6cdf0cc11d3f25e50496f157a5ed87868cb431962b14b8",
                registryDigest(StarTrek.getInstance().getSetCardInfo()));
        assertEquals("5258a205fb746d604e3cdb6e0618e009014e775145b3030c5afc5f2c9a7b27e9",
                registryDigest(Stardates.getInstance().getSetCardInfo()));
    }

    private String registryDigest(List<SetCardInfo> rows) throws Exception {
        List<String> sorted = new ArrayList<>();
        for (SetCardInfo row : rows) {
            sorted.add(row.getCardNumber() + "|" + row.getName() + "|" + row.getRarity().name()
                    + "|" + row.getCardClass().getName() + "\n");
        }
        java.util.Collections.sort(sorted);
        return sha256(String.join("", sorted));
    }

    private String sha256(String data) throws Exception {
        StringBuilder hex = new StringBuilder();
        for (byte b : MessageDigest.getInstance("SHA-256").digest(data.getBytes(StandardCharsets.UTF_8))) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }

    @Test
    public void publicEntryPointProducesAPack() {
        assertTrue(StarTrek.getInstance().hasBoosters());
        checkPack(StarTrek.getInstance().createBooster());
    }

    @Test
    public void fixedStreamsMatchIndependentSourceIntersection() throws Exception {
        // Independent reproduction from MTGJSON play sheets sorted by weight then number.
        // Each stream hashes 512 lines of 14 comma-delimited SET:number pairs plus LF.
        stream(42, 250, 184, 78, 23, "ffcf795882da79f9cb44779ae99f595fbfeaaee5c68b7e93c7e8d558ea329324");
        stream(20261213, 241, 187, 84, 15, "14f176d5aa66787862e7fc3f3e6d9fde08f9056b8621e9c90e33efc2ecd4e863");
        stream(8901, 259, 174, 79, 21, "fa5f162362a46345df311e4c1d4d3c8914d5a71a21958816c517c1a2b1ec3017");
    }

    private void stream(int seed, int dual, int standard, int full, int sds, String digest) throws Exception {
        Random random = new Random(seed);
        StringBuilder all = new StringBuilder();
        int[] counts = new int[4];
        for (int i = 0; i < 512; i++) {
            List<Card> pack = StarTrekPlayBooster.create(StarTrek.getInstance().getSetCardInfo(),
                    Stardates.getInstance().getSetCardInfo(), random);
            checkPack(pack);
            int land = Integer.parseInt(pack.get(13).getCardNumber());
            counts[land < 307 ? 0 : land >= 317 ? 1 : 2]++;
            if ("SDS".equals(pack.get(6).getExpansionSetCode())) {
                counts[3]++;
            }
            for (int j = 0; j < pack.size(); j++) {
                Card card = pack.get(j);
                all.append(card.getExpansionSetCode()).append(':').append(card.getCardNumber())
                        .append(j == 13 ? '\n' : ',');
            }
        }
        assertArrayEquals(new int[]{dual, standard, full, sds}, counts);
        assertEquals(digest, sha256(all.toString()));
    }

    private void checkPack(List<Card> pack) {
        assertEquals(14, pack.size());
        Set<Integer> planets = new HashSet<>(Arrays.asList(275, 277, 280, 281, 283, 288, 291, 293, 294, 305));
        Set<Integer> ordinary = new HashSet<>();
        for (int j = 0; j < pack.size(); j++) {
            Card card = pack.get(j);
            assertNotNull(card);
            int n = Integer.parseInt(card.getCardNumber());
            if ("SDS".equals(card.getExpansionSetCode())) {
                assertEquals(6, j);
                assertEquals(Rarity.MYTHIC, card.getRarity());
                assertTrue(n >= 1 && n <= 30);
                continue;
            }
            assertEquals("TRK", card.getExpansionSetCode());
            if (j == 13) {
                if (planets.contains(n)) {
                    assertTrue(card.hasSubtype(SubType.PLANET, null));
                } else {
                    assertTrue(n >= 307 && n <= 326);
                    assertEquals(Rarity.LAND, card.getRarity());
                }
            } else {
                assertFalse(planets.contains(n) || (n >= 307 && n <= 326));
                if (j < 10) {
                    assertTrue(ordinary.add(n));
                    assertEquals(j < 7 ? Rarity.COMMON : Rarity.UNCOMMON, card.getRarity());
                } else if (j == 11) {
                    assertTrue(card.getRarity() == Rarity.RARE || card.getRarity() == Rarity.MYTHIC);
                }
            }
        }
    }

    @Test
    public void missingOrDuplicatedRegistrationsCannotBeReplaced() {
        for (String number : Arrays.asList("111", "307", "275", "340")) {
            List<SetCardInfo> main = new ArrayList<>(StarTrek.getInstance().getSetCardInfo());
            assertTrue(main.removeIf(x -> x.getCardNumber().equals(number)));
            assertThrows(IllegalStateException.class, () -> StarTrekPlayBooster.create(main,
                    Stardates.getInstance().getSetCardInfo(), new Random(42)));
        }
        List<SetCardInfo> sds = new ArrayList<>(Stardates.getInstance().getSetCardInfo());
        assertTrue(sds.removeIf(x -> x.getCardNumber().equals("1")));
        assertThrows(IllegalStateException.class, () -> StarTrekPlayBooster.create(
                StarTrek.getInstance().getSetCardInfo(), sds, new Random(42)));
        List<SetCardInfo> main = new ArrayList<>(StarTrek.getInstance().getSetCardInfo());
        main.add(main.get(0));
        assertThrows(IllegalStateException.class, () -> StarTrekPlayBooster.create(main,
                Stardates.getInstance().getSetCardInfo(), new Random(42)));
    }
}
