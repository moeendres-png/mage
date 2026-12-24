package mage.cards.h;

import mage.Mana;
import mage.abilities.Ability;
import mage.abilities.SpecialAction;
import mage.abilities.common.ActivateAsSorceryActivatedAbility;
import mage.abilities.costs.common.TapSourceCost;
import mage.abilities.costs.mana.ActivationManaAbilityStep;
import mage.abilities.costs.mana.AlternateManaPaymentAbility;
import mage.abilities.costs.mana.GenericManaCost;
import mage.abilities.costs.mana.ManaCost;
import mage.abilities.effects.OneShotEffect;
import mage.abilities.effects.common.DrawCardSourceControllerEffect;
import mage.abilities.mana.ManaOptions;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.AbilityType;
import mage.constants.CardType;
import mage.constants.Outcome;
import mage.constants.SubType;
import mage.constants.Zone;
import mage.filter.common.FilterControlledCreaturePermanent;
import mage.filter.predicate.mageobject.AnotherPredicate;
import mage.filter.predicate.permanent.TappedPredicate;
import mage.game.Game;
import mage.game.permanent.Permanent;
import mage.game.stack.StackAbility;
import mage.game.stack.StackObject;
import mage.players.Player;
import mage.target.common.TargetControlledPermanent;
import mage.util.ManaUtil;

import java.util.UUID;

/**
 * @author xmage-fork
 */
public final class HeirloomEpic extends CardImpl {

    public HeirloomEpic(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.ARTIFACT}, "{1}");

        this.subtype.add(SubType.BOOK);

        // {4}, {T}: Draw a card. For each mana in this ability's activation cost, you may tap an untapped
        // creature you control rather than pay that mana. Activate only as a sorcery.
        this.addAbility(new HeirloomEpicAbility());
    }

    private HeirloomEpic(final HeirloomEpic card) {
        super(card);
    }

    @Override
    public HeirloomEpic copy() {
        return new HeirloomEpic(this);
    }
}

/**
 * The payment with creatures covers whatever is still unpaid after the mana abilities: 601.2g comes before
 * 601.2h, so no mana ability may follow it (e.g. to sacrifice a creature that was just tapped to pay).
 */
class HeirloomEpicAbility extends ActivateAsSorceryActivatedAbility implements AlternateManaPaymentAbility {

    private static final FilterControlledCreaturePermanent filter
            = new FilterControlledCreaturePermanent("untapped creature you control to pay with");

    static {
        filter.add(TappedPredicate.UNTAPPED);
        // the source taps for {T}
        filter.add(AnotherPredicate.instance);
    }

    HeirloomEpicAbility() {
        super(new DrawCardSourceControllerEffect(1), new GenericManaCost(4));
        this.addCost(new TapSourceCost());
    }

    private HeirloomEpicAbility(final HeirloomEpicAbility ability) {
        super(ability);
    }

    @Override
    public HeirloomEpicAbility copy() {
        return new HeirloomEpicAbility(this);
    }

    @Override
    public String getRule() {
        return super.getRule().replace(
                " Activate only as a sorcery.",
                " For each mana in this ability's activation cost, you may tap an untapped creature you control "
                        + "rather than pay that mana. Activate only as a sorcery."
        );
    }

    private boolean isPaymentFor(Ability paying) {
        // the card's spell ability asks too, creatures don't help with that
        return paying instanceof HeirloomEpicAbility && paying.getOriginalId().equals(getOriginalId());
    }

    @Override
    public ActivationManaAbilityStep useOnActivationManaAbilityStep() {
        return ActivationManaAbilityStep.AFTER;
    }

    @Override
    public ManaOptions getManaOptions(UUID playerId, Ability source, Game game, ManaCost unpaid) {
        ManaOptions options = new ManaOptions();
        if (isPaymentFor(source)) {
            int count = game.getBattlefield().count(filter, playerId, source, game);
            if (count > 0) {
                // any type: an increased cost can have colored mana
                options.addMana(Mana.AnyMana(count));
            }
        }
        return options;
    }

    @Override
    public void addSpecialAction(Ability source, Game game) {
        if (!isPaymentFor(source)) {
            return;
        }
        int unpaid = countUnpaid(source.getManaCostsToPay());
        if (unpaid < 1) {
            return;
        }
        SpecialAction specialAction = new HeirloomEpicSpecialAction(this);
        specialAction.setControllerId(source.getControllerId());
        specialAction.setSourceId(source.getSourceId());
        specialAction.addTarget(new TargetControlledPermanent(unpaid, unpaid, filter, true));
        if (specialAction.canActivate(source.getControllerId(), game).canActivate()) {
            game.getState().getSpecialActions().add(specialAction);
        }
    }

    static int countUnpaid(ManaCost cost) {
        // one creature for each unpaid mana, of any type
        return ManaUtil.getUnpaidGeneric(cost) + (int) ManaUtil
                .getUnpaidParts(cost)
                .stream()
                .filter(part -> ManaUtil.getUnpaidGeneric(part) == 0)
                .count();
    }
}

class HeirloomEpicSpecialAction extends SpecialAction {

    HeirloomEpicSpecialAction(AlternateManaPaymentAbility manaAbility) {
        super(Zone.ALL, manaAbility);
        this.abilityType = AbilityType.SPECIAL_MANA_PAYMENT;
        setRuleVisible(false);
        this.addEffect(new HeirloomEpicPaymentEffect());
    }

    private HeirloomEpicSpecialAction(final HeirloomEpicSpecialAction ability) {
        super(ability);
    }

    @Override
    public HeirloomEpicSpecialAction copy() {
        return new HeirloomEpicSpecialAction(this);
    }
}

class HeirloomEpicPaymentEffect extends OneShotEffect {

    HeirloomEpicPaymentEffect() {
        super(Outcome.Tap);
        this.staticText = "Tap creatures to pay all of the remaining mana";
    }

    private HeirloomEpicPaymentEffect(final HeirloomEpicPaymentEffect effect) {
        super(effect);
    }

    @Override
    public HeirloomEpicPaymentEffect copy() {
        return new HeirloomEpicPaymentEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        Player controller = game.getPlayer(source.getControllerId());
        if (controller == null) {
            return false;
        }
        // the ability being activated is on the stack while its costs are paid
        Ability paying = null;
        for (StackObject stackObject : game.getStack()) {
            if (stackObject instanceof StackAbility
                    && stackObject.getStackAbility() instanceof HeirloomEpicAbility
                    && stackObject.getSourceId().equals(source.getSourceId())) {
                paying = stackObject.getStackAbility();
                break;
            }
        }
        if (paying == null) {
            return false;
        }
        ManaCost cost = paying.getManaCostsToPay();
        for (UUID creatureId : this.getTargetPointer().getTargets(game, source)) {
            Permanent creature = game.getPermanent(creatureId);
            if (creature == null || HeirloomEpicAbility.countUnpaid(cost) == 0
                    || creature.isTapped() || !creature.tap(source, game)) {
                continue;
            }
            if (ManaUtil.getUnpaidGeneric(cost) > 0) {
                ManaUtil.payGeneric(cost, 1, null);
            } else {
                ManaCost part = ManaUtil.getUnpaidParts(cost).get(0);
                part.setPayment(part.getMana());
            }
            game.informPlayers(controller.getLogName() + " taps " + creature.getLogName() + " to pay one mana");
        }
        return true;
    }
}
