package mage.sets;

import mage.cards.Card;
import mage.cards.ExpansionSet;
import mage.cards.repository.CardInfo;
import mage.constants.SetType;

import java.util.List;

/**
 * MTGJSON 5.3.0+20261213, https://mtgjson.com/api/v5/4BB.json (MIT).
 * Supported subset of 4ED printings. No substitutes for the missing rares:
 * 83 Magical Hack, 102 Sleight of Mind, 225 Tempest Efreet, 267 Rebirth, 303 Bronze Tablet.
 * Default draft slots only, not historical sheet odds or a starter generator.
 */
public final class FourthEditionForeignBlackBorder extends ExpansionSet {

    private static final FourthEditionForeignBlackBorder instance = new FourthEditionForeignBlackBorder();

    public static FourthEditionForeignBlackBorder getInstance() {
        return instance;
    }

    private FourthEditionForeignBlackBorder() {
        super("Fourth Edition Foreign Black Border", "4BB", ExpansionSet.buildDate(1995, 4, 1), SetType.CORE);
        parentSet = FourthEdition.getInstance();
        // The parent has a second El-Hajjaj (134+) absent from 4BB.
        for (SetCardInfo card : parentSet.getSetCardInfo()) {
            if ("134+".equals(card.getCardNumber())) {
                continue;
            }
            // Only 134 exists in 4BB; do not inherit 4ED's alternate-art marker.
            cards.add("134".equals(card.getCardNumber())
                    ? new SetCardInfo(card.getName(), card.getCardNumber(), card.getRarity(), card.getCardClass(), RETRO_ART)
                    : card);
        }
        enableDraftBooster(378, 0, 11, 3, 1);
        hasBasicLands = true;
        ratioBoosterMythic = 0;
    }

    @Override
    protected void addToBooster(List<Card> booster, List<CardInfo> pool) {
        int position = booster.size();
        super.addToBooster(booster, pool);
        if (booster.size() > position) {
            // CardScanner only adds missing rows. Correct the detached draw from
            // an older catalog before addReprints can substitute the parent's 134+.
            Card drawn = booster.get(position);
            if ("4BB".equals(drawn.getExpansionSetCode()) && "134".equals(drawn.getCardNumber())) {
                drawn.setUsesVariousArt(false);
            }
        }
    }
}
