package mage.cards.g;

import mage.MageInt;
import mage.abilities.Ability;
import mage.abilities.Mode;
import mage.abilities.common.AsEntersBattlefieldAbility;
import mage.abilities.common.SpellCastOpponentTriggeredAbility;
import mage.abilities.effects.common.ChooseModeEffect;
import mage.abilities.effects.common.DrawCardSourceControllerEffect;
import mage.abilities.effects.common.GainLifeEffect;
import mage.abilities.effects.common.LoseLifeOpponentsEffect;
import mage.abilities.effects.common.counter.AddCountersSourceEffect;
import mage.abilities.hint.common.ModesAlreadyUsedHint;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.ModeChoice;
import mage.constants.SubType;
import mage.constants.SuperType;
import mage.counters.CounterType;
import mage.game.Game;
import mage.game.events.GameEvent;
import mage.game.stack.Spell;

import java.util.UUID;

/**
 * @author commander-lab
 */
public final class GollumRiddleMaster extends CardImpl {

    public GollumRiddleMaster(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.CREATURE}, "{1}{B}");

        this.supertype.add(SuperType.LEGENDARY);
        this.subtype.add(SubType.HALFLING);
        this.subtype.add(SubType.HORROR);
        this.power = new MageInt(3);
        this.toughness = new MageInt(1);

        // As Gollum enters, choose odd or even.
        this.addAbility(new AsEntersBattlefieldAbility(new ChooseModeEffect(ModeChoice.ODD, ModeChoice.EVEN)));

        // Whenever an opponent casts a spell with mana value of the chosen quality, choose one that hasn't been chosen --
        // * Put a +1/+1 counter on Gollum.
        Ability ability = new GollumRiddleMasterTriggeredAbility();
        ability.getModes().setLimitUsageByOnce(false);
        ability.setModeTag("counter");

        // * Each opponent loses 2 life and you gain 2 life.
        ability.addMode(new Mode(new LoseLifeOpponentsEffect(2))
                .addEffect(new GainLifeEffect(2).concatBy("and"))
                .setModeTag("drain"));

        // * Draw a card.
        ability.addMode(new Mode(new DrawCardSourceControllerEffect(1)).setModeTag("draw"));
        ability.addHint(ModesAlreadyUsedHint.instance);
        this.addAbility(ability);
    }

    private GollumRiddleMaster(final GollumRiddleMaster card) {
        super(card);
    }

    @Override
    public GollumRiddleMaster copy() {
        return new GollumRiddleMaster(this);
    }
}

class GollumRiddleMasterTriggeredAbility extends SpellCastOpponentTriggeredAbility {

    GollumRiddleMasterTriggeredAbility() {
        super(new AddCountersSourceEffect(CounterType.P1P1.createInstance()), false);
        setTriggerPhrase("Whenever an opponent casts a spell with mana value of the chosen quality, ");
    }

    private GollumRiddleMasterTriggeredAbility(final GollumRiddleMasterTriggeredAbility o) {
        super(o);
    }

    @Override
    public GollumRiddleMasterTriggeredAbility copy() {
        return new GollumRiddleMasterTriggeredAbility(this);
    }

    @Override
    public boolean checkTrigger(GameEvent event, Game game) {
        if (!super.checkTrigger(event, game)) {
            return false;
        }
        Spell spell = game.getStack().getSpell(event.getTargetId());
        if (spell == null) {
            return false;
        }
        ModeChoice needed = spell.getManaValue() % 2 == 0 ? ModeChoice.EVEN : ModeChoice.ODD;
        return needed.checkMode(game, this);
    }
}
