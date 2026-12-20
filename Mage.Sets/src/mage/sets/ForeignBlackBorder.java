package mage.sets;

import mage.cards.ExpansionSet;
import mage.constants.Rarity;
import mage.constants.SetType;

/**
 * MTGJSON 5.3.0+20261213, https://mtgjson.com/api/v5/FBB.json (MIT).
 * Supported subset of 3ED printings. No substitutes for the missing rares:
 * 65 Magical Hack, 81 Sleight of Mind, 97 Contract from Below, 100 Darkpact, 103 Demonic Attorney.
 * Default draft slots only, not historical sheet odds or a starter generator.
 */
public final class ForeignBlackBorder extends ExpansionSet {

    private static final ForeignBlackBorder instance = new ForeignBlackBorder();

    public static ForeignBlackBorder getInstance() {
        return instance;
    }

    private ForeignBlackBorder() {
        super("Foreign Black Border", "FBB", ExpansionSet.buildDate(1994, 4, 11), SetType.CORE);
        parentSet = RevisedEdition.getInstance();
        cards.addAll(parentSet.getSetCardInfo());
        // The extra German Forest variant is not present in the parent set.
        cards.add(new SetCardInfo("Forest", "306a", Rarity.LAND, mage.cards.basiclands.Forest.class, RETRO_ART_USE_VARIOUS));
        enableDraftBooster(306, 0, 11, 3, 1);
        hasBasicLands = true;
        ratioBoosterMythic = 0;
    }
}
