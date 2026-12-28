package mage.watchers.common;

import mage.MageObjectReference;
import mage.constants.WatcherScope;
import mage.game.Game;
import mage.game.events.GameEvent;
import mage.game.permanent.Permanent;
import mage.watchers.Watcher;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * @author Quercitron
 */
public class BlockedThisTurnWatcher extends Watcher {

    private final Set<MageObjectReference> blockedThisTurnCreatures = new LinkedHashSet<>();

    public BlockedThisTurnWatcher() {
        super(WatcherScope.GAME);
    }

    @Override
    public void watch(GameEvent event, Game game) {
        if (event.getType() == GameEvent.EventType.BLOCKER_DECLARED) {
            this.blockedThisTurnCreatures.add(new MageObjectReference(event.getSourceId(), game));
        }
    }

    public Set<MageObjectReference> getBlockedThisTurnCreatures() {
        return this.blockedThisTurnCreatures;
    }

    public boolean checkIfBlocked(Permanent permanent, Game game) {
        return blockedThisTurnCreatures.stream().anyMatch(mor -> mor.refersTo(permanent, game));
    }

    @Override
    public void reset() {
        super.reset();
        blockedThisTurnCreatures.clear();
    }

}
