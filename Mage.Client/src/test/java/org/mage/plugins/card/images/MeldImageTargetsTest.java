package org.mage.plugins.card.images;

import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.cards.ExpansionSet;
import mage.cards.Sets;
import mage.cards.repository.CardInfo;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class MeldImageTargetsTest {

    @Test
    public void onlyRegisteredMeldImagesAreQueuedWithoutDownloading() {
        List<CardInfo> cards = new ArrayList<>();
        add(cards, "BRO", "193", "256", "256b");
        add(cards, "SIR", "271", "161", "161b");
        add(cards, "INR", "14", "24", "14b");
        add(cards, "V17", "5", "10", "5b");
        add(cards, "PEMN", "204s", "130s", "130bs");
        add(cards, "SLD", "1336", "1336b", "1388b");
        add(cards, "FIN", "99", "99b", "381b", "446b", "526b");
        add(cards, "ZNR", "180"); // Bala Ged Recovery, modal double-faced card

        // Redownload mode builds the target list without inspecting image files.
        List<CardDownloadData> targets = DownloadPicturesService.prepareMissingCards(cards, true)
                .stream().filter(target -> !target.isToken()).collect(Collectors.toList());
        assertEquals(cards.size() + 1, targets.size());
        for (CardInfo card : cards) {
            assertEquals(card.toString(), 1, targets.stream()
                    .filter(target -> !target.isSecondSide())
                    .filter(target -> card.getSetCode().equals(target.getSet()))
                    .filter(target -> card.getCardNumber().equals(target.getCollectorId()))
                    .filter(target -> card.getName().equals(target.getName())).count());
        }
        assertTrue(targets.stream().anyMatch(target -> target.isSecondSide()
                && "ZNR".equals(target.getSet()) && "180".equals(target.getCollectorId())
                && "Bala Ged Sanctuary".equals(target.getName())));
    }

    private void add(List<CardInfo> cards, String code, String... numbers) {
        for (String number : numbers) {
            ExpansionSet.SetCardInfo info = Sets.findSet(code).getSetCardInfo().stream()
                    .filter(row -> number.equals(row.getCardNumber())).findFirst().get();
            cards.add(new CardInfo(CardImpl.createCard(info.getCardClass(), new CardSetInfo(
                    info.getName(), code, number, info.getRarity(), info.getGraphicInfo()))));
        }
    }
}
