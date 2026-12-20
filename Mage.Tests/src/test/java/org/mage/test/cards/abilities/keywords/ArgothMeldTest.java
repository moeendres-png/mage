package org.mage.test.cards.abilities.keywords;

import mage.cards.Card;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.cards.ExpansionSet;
import mage.cards.Sets;
import mage.cards.t.TitaniaGaeaIncarnate;
import org.junit.Test;

import static org.junit.Assert.*;

public class ArgothMeldTest {

    @Test
    public void bothBroFrontsResolveToTheSameTitania() {
        Card argoth = printing("BRO", "256");
        Card titania = printing("BRO", "193");
        assertEquals("Argoth, Sanctum of Nature", argoth.getName());
        assertEquals("Titania, Voice of Gaea", titania.getName());
        assertTrue(argoth.meldsWith(titania));
        assertTrue(titania.meldsWith(argoth));
        for (Card front : new Card[]{argoth, titania}) {
            assertSame(TitaniaGaeaIncarnate.class, front.getMeldsToClazz());
            Card result = front.getMeldsToCard();
            assertNotNull(result);
            assertEquals("Titania, Gaea Incarnate", result.getName());
            assertEquals("256b", result.getCardNumber());
        }
    }

    @Test
    public void hanweirStillResolvesToItsOwnTownship() {
        Card battlements = printing("EMN", "204");
        Card garrison = printing("EMN", "130a");
        assertTrue(battlements.meldsWith(garrison));
        assertFalse(battlements.meldsWith(printing("BRO", "256")));
        assertEquals("Hanweir, the Writhing Township", battlements.getMeldsToCard().getName());
        assertEquals("Hanweir, the Writhing Township", garrison.getMeldsToCard().getName());
    }

    @Test
    public void useOnlyAnUnambiguousResultInTheSameSet() {
        Card sir = printing("SIR", "271").getMeldsToCard();
        assertNotNull(sir);
        assertEquals("SIR", sir.getExpansionSetCode());
        assertEquals("161b", sir.getCardNumber());
        assertNull(printing("SLD", "1336").getMeldsToCard());
        assertNull(printing("FIN", "99").getMeldsToCard());
    }

    private Card printing(String code, String number) {
        ExpansionSet.SetCardInfo info = Sets.findSet(code).getSetCardInfo().stream()
                .filter(row -> number.equals(row.getCardNumber())).findFirst().get();
        return CardImpl.createCard(info.getCardClass(), new CardSetInfo(
                info.getName(), code, number, info.getRarity(), info.getGraphicInfo()));
    }
}
