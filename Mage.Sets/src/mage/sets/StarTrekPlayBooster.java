package mage.sets;

import mage.cards.Card;
import mage.constants.Rarity;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.cards.ExpansionSet.SetCardInfo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Play slots: https://magic.wizards.com/en/news/feature/collecting-star-trek
 * Sheet weights: MTGJSON 5.3.0+20261213 TRK.json and SDS.json (MIT), booster.play.
 * Planet cards and SDS registrations: magefree/mage 3559c758d9db (MIT; see LICENSE.txt).
 *
 * A partial card pool, not retail odds: restrict each sheet to implemented printings
 * but keep each slot's full rarity distribution. No finish flag or token is simulated. The foil
 * and nonfoil land sheets agree. Collector-only reprints are not eligible.
 */
final class StarTrekPlayBooster {

    private static final Pattern NUMBER = Pattern.compile("[1-9][0-9]*");

    private StarTrekPlayBooster() {
    }

    private static final Sheet common = new Sheet()
            .add(2, 111)
            .add(3, 8, 12, 15, 17, 19, 22, 34, 35, 36, 38, 50, 51,
                    59, 60, 65, 92, 93, 95, 97, 105, 114, 124, 126, 141,
                    144, 152, 161, 163, 164, 168, 172, 189, 190, 192, 195, 203,
                    207, 213, 224, 225, 262, 270);
    private static final Sheet uncommon = new Sheet()
            .add(4, 94, 121, 125)
            .add(6, 29, 62, 87, 99, 115, 117, 138, 154, 156, 158, 183, 208,
                    216, 218);
    private static final Sheet rareMythic = new Sheet(0, 0, 2560, 400)
            .add(1, 340, 386)
            .add(2, 366, 415, 418, 427)
            .add(4, 392, 393, 394, 395, 396, 397, 398, 399, 400, 401)
            .add(14, 13, 142, 187)
            .add(16, 261)
            .add(28, 109, 278, 279, 285, 286, 289, 295, 298, 299, 301, 306)
            .add(32, 228, 273);
    private static final Sheet wildcard = new Sheet(8264167560L, 22711625640L, 7137123840L, 1115175600L)
            .add(2787939, 340, 386)
            .add(5575878, 366, 415, 418, 427)
            .add(11151756, 392, 393, 394, 395, 396, 397, 398, 399, 400, 401)
            .add(39031146, 13, 142, 187)
            .add(44607024, 261)
            .add(68017840, 111)
            .add(78062292, 109, 278, 279, 285, 286, 289, 295, 298, 299, 301, 306)
            .add(89214048, 228, 273)
            .add(102026760, 8, 12, 15, 17, 19, 22, 34, 35, 36, 38, 50, 51,
                    59, 60, 65, 92, 93, 95, 97, 105, 114, 124, 126, 141,
                    144, 152, 161, 163, 164, 168, 172, 189, 190, 192, 195, 203,
                    207, 213, 224, 225, 262, 270)
            .add(137646216, 94, 121, 125)
            .add(206469324, 29, 62, 87, 99, 115, 117, 138, 154, 156, 158, 183, 208,
                    216, 218);
    private static final Sheet foil = new Sheet(2608, 1944, 426, 72)
            .add(1, 340, 366, 386, 418)
            .add(2, 13, 142, 187, 261, 392, 393, 394, 395, 396, 397, 398, 399,
                    400, 401, 415, 427)
            .add(4, 109, 228, 273, 278, 279, 285, 286, 289, 295, 298, 299, 301,
                    306)
            .add(16, 29, 62, 87, 94, 99, 115, 117, 121, 125, 138, 154, 156,
                    158, 183, 208, 216, 218)
            .add(32, 8, 12, 15, 17, 19, 22, 34, 35, 36, 38, 50, 51,
                    59, 60, 65, 92, 93, 95, 97, 105, 111, 114, 124, 126,
                    141, 144, 152, 161, 163, 164, 168, 172, 189, 190, 192, 195,
                    203, 207, 213, 224, 225, 262, 270);
    private static final Sheet land = new Sheet()
            .add(1, 307, 308, 309, 310, 311, 312, 313, 314, 315, 316)
            .add(2, 317, 318, 319, 320, 321, 322, 323, 324, 325, 326)
            .add(3, 275, 277, 280, 281, 283, 288, 291, 293, 294, 305);

    static List<Card> create(List<SetCardInfo> main, List<SetCardInfo> inserts, Random random) {
        Map<Integer, SetCardInfo> trk = index(main);
        Map<Integer, SetCardInfo> sds = index(inserts);
        for (int i = 1; i <= 30; i++) {
            require(sds, i, "SDS");
        }
        List<Card> pack = new ArrayList<>(14);
        boolean replaceCommon = random.nextInt(25) == 0;
        common.draw(pack, trk, replaceCommon ? 6 : 7, random);
        if (replaceCommon) {
            pack.add(make("SDS", sds.get(random.nextInt(30) + 1)));
        }
        uncommon.draw(pack, trk, 3, random);
        wildcard.draw(pack, trk, 1, random);
        rareMythic.draw(pack, trk, 1, random);
        foil.draw(pack, trk, 1, random);
        land.draw(pack, trk, 1, random);
        return pack;
    }

    private static Map<Integer, SetCardInfo> index(List<SetCardInfo> rows) {
        Map<Integer, SetCardInfo> result = new HashMap<>();
        for (SetCardInfo row : rows) {
            if (NUMBER.matcher(row.getCardNumber()).matches()
                    && result.put(Integer.parseInt(row.getCardNumber()), row) != null) {
                throw new IllegalStateException("Duplicate play printing: " + row.getCardNumber());
            }
        }
        return result;
    }

    private static void require(Map<Integer, SetCardInfo> cards, int number, String code) {
        if (!cards.containsKey(number)) {
            throw new IllegalStateException("Missing play printing: " + code + " " + number);
        }
    }

    private static Card make(String code, SetCardInfo info) {
        Card card = CardImpl.createCard(info.getCardClass(), new CardSetInfo(
                info.getName(), code, info.getCardNumber(), info.getRarity(), info.getGraphicInfo()));
        if (card == null) {
            throw new IllegalStateException("Cannot create play printing: " + code + " " + info.getCardNumber());
        }
        return card;
    }

    private static final class Sheet {
        private final Map<Integer, Integer> weights = new LinkedHashMap<>();
        private long total;
        private final Map<Rarity, Long> fullRarity = new LinkedHashMap<>();
        private long fullTotal;

        Sheet() {
        }

        // Full MTGJSON sheet weights, before filtering out unsupported printings.
        Sheet(long common, long uncommon, long rare, long mythic) {
            fullRarity.put(Rarity.COMMON, common);
            fullRarity.put(Rarity.UNCOMMON, uncommon);
            fullRarity.put(Rarity.RARE, rare);
            fullRarity.put(Rarity.MYTHIC, mythic);
            fullTotal = common + uncommon + rare + mythic;
        }

        private Rarity chooseRarity(Random random) {
            long choice = (long) (random.nextDouble() * fullTotal);
            for (Map.Entry<Rarity, Long> entry : fullRarity.entrySet()) {
                choice -= entry.getValue();
                if (choice < 0) {
                    return entry.getKey();
                }
            }
            throw new IllegalStateException("Invalid rarity sheet");
        }

        Sheet add(int weight, int... numbers) {
            for (int number : numbers) {
                if (weight <= 0 || weights.put(number, weight) != null) {
                    throw new IllegalArgumentException("Invalid sheet entry " + number);
                }
                total += weight;
            }
            return this;
        }

        // Without replacement on this sheet, independently of other slots.
        void draw(List<Card> pack, Map<Integer, SetCardInfo> cards, int count, Random random) {
            for (int number : weights.keySet()) {
                require(cards, number, "TRK");
            }
            Set<Integer> drawn = new HashSet<>();
            Rarity selected = fullRarity.isEmpty() ? null : chooseRarity(random);
            long remaining = total;
            if (selected != null) {
                for (Map.Entry<Integer, Integer> entry : weights.entrySet()) {
                    if (cards.get(entry.getKey()).getRarity() != selected) {
                        drawn.add(entry.getKey());
                        remaining -= entry.getValue();
                    }
                }
            }
            for (int i = 0; i < count; i++) {
                if (remaining <= 0) {
                    throw new IllegalStateException("Insufficient play sheet");
                }
                long pick = (long) (random.nextDouble() * remaining);
                for (Map.Entry<Integer, Integer> entry : weights.entrySet()) {
                    int number = entry.getKey();
                    if (drawn.contains(number)) {
                        continue;
                    }
                    pick -= entry.getValue();
                    if (pick < 0) {
                        pack.add(make("TRK", cards.get(number)));
                        drawn.add(number);
                        remaining -= entry.getValue();
                        break;
                    }
                }
            }
        }
    }
}
