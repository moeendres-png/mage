package mage.server.draft;

import mage.game.draft.Draft;
import mage.interfaces.callback.ClientCallback;
import mage.interfaces.callback.ClientCallbackMethod;
import mage.server.managers.DraftManager;
import mage.server.managers.ManagerFactory;
import mage.view.DraftPickView;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * @author BetaSteward_at_googlemail.com
 */
public class DraftManagerImpl implements DraftManager {

    private final ManagerFactory managerFactory;
    private final ConcurrentMap<UUID, DraftController> draftControllers = new ConcurrentHashMap<>();

    public DraftManagerImpl(ManagerFactory managerFactory) {
        this.managerFactory = managerFactory;
    }

    @Override
    public UUID createDraftSession(Draft draft, ConcurrentHashMap<UUID, UUID> userPlayerMap, UUID tableId) {
        DraftController draftController = new DraftController(managerFactory, draft, userPlayerMap, tableId);
        draftControllers.put(draft.getId(), draftController);
        draftController.checkStart();
        return draftController.getSessionId();
    }

    @Override
    public void joinDraft(UUID draftId, UUID userId) {
        DraftController controller = draftControllers.get(draftId);
        if (controller == null || !controller.join(userId)) {
            // joinDraft is dispatched asynchronously; close any panel opened by a late START_DRAFT.
            managerFactory.userManager().getUser(userId).ifPresent(user ->
                    user.fireCallback(new ClientCallback(ClientCallbackMethod.DRAFT_OVER, draftId)));
        }
    }

    @Override
    public void destroyChatSession(UUID gameId) {
        draftControllers.remove(gameId);
    }

    @Override
    public DraftPickView sendCardPick(UUID draftId, UUID userId, UUID cardId, Set<UUID> hiddenCards) {
        DraftController controller = draftControllers.get(draftId);
        return controller == null ? null : controller.sendCardPick(userId, cardId, hiddenCards);
    }

    @Override
    public void sendCardMark(UUID draftId, UUID userId, UUID cardId) {
        draftControllers.get(draftId).sendCardMark(userId, cardId);
    }
    
    @Override
    public void setBoosterLoaded(UUID draftId, UUID userId) {
        draftControllers.get(draftId).setBoosterLoaded(userId);
    }

    @Override
    public void removeSession(UUID userId) {
        for (DraftController controller : draftControllers.values()) {
            controller.kill(userId);
        }
    }

    @Override
    public void kill(UUID draftId, UUID userId) {
        draftControllers.get(draftId).kill(userId);
    }

    @Override
    public void removeDraft(UUID draftId) {
        draftControllers.remove(draftId);
    }

    @Override
    public DraftController getControllerByDraftId(UUID draftId) {
        return draftControllers.get(draftId);
    }

    @Override
    public Optional<DraftController> getController(UUID tableId) {
        return draftControllers.values().stream().filter(controller -> controller.getTableId().equals(tableId)).findFirst();
    }
}
