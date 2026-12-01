package portal.service;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import portal.model.ActionState;
import portal.model.ClientAction;
import portal.model.User;

/**
 * Task 3 (CF-02): client actions and status updates.
 * Holds actions in memory for now; later it can read from the team's DataRepository.
 * Every method only shows a user the actions of projects they can access (FR-01, FR-03).
 */
public class ClientActionService {

    private final Map<String, ClientAction> actions = new LinkedHashMap<>();

    /** Used by the demo-data loader. */
    public void add(ClientAction action) {
        actions.put(action.getActionId(), action);
    }

    private boolean isVisibleTo(User user, ClientAction action) {
        return user != null && user.canAccessProject(action.getProjectId());
    }

    /** All actions the user may see, in any state (FR-03). */
    public List<ClientAction> getVisibleActions(User user) {
        List<ClientAction> result = new ArrayList<>();
        for (ClientAction a : actions.values()) {
            if (isVisibleTo(user, a)) {
                result.add(a);
            }
        }
        return result;
    }

    /** Visible actions of one project. */
    public List<ClientAction> getVisibleActionsForProject(User user, String projectId) {
        List<ClientAction> result = new ArrayList<>();
        for (ClientAction a : getVisibleActions(user)) {
            if (a.getProjectId().equals(projectId)) {
                result.add(a);
            }
        }
        return result;
    }

    /** For the home summary (FR-04): actions assigned to this user that still need an answer. */
    public List<ClientAction> getActionsNeedingResponse(User user) {
        List<ClientAction> result = new ArrayList<>();
        for (ClientAction a : getVisibleActions(user)) {
            boolean mine = a.getAssignedTo() != null
                    && a.getAssignedTo().getUserId().equals(user.getUserId());
            if (mine && a.getState().needsClientResponse()) {
                result.add(a);
            }
        }
        return result;
    }

    /** One action. An action the user cannot see gives the same generic NOT_FOUND as a missing one. */
    public ClientAction getAction(User user, String actionId) {
        ClientAction a = actions.get(actionId);
        if (a == null || !isVisibleTo(user, a)) {
            throw new ActionException(ActionError.NOT_FOUND);
        }
        return a;
    }

    /** The client responds to an action (state becomes SUBMITTED). */
    public void respond(User user, String actionId, String text) {
        getAction(user, actionId).respond(user, text);
    }

    /**
     * Simulates Ting reviewing a submitted response (the portal has no Ting staff screen).
     * accepted = true -> ACCEPTED, false -> CHANGES_REQUESTED. Only SUBMITTED actions can be reviewed.
     */
    public void reviewAction(String actionId, boolean accepted) {
        ClientAction a = actions.get(actionId);
        if (a == null) {
            throw new ActionException(ActionError.NOT_FOUND);
        }
        a.updateState(accepted ? ActionState.ACCEPTED : ActionState.CHANGES_REQUESTED);
    }

    /** How many visible actions are in each state (handy for project cards). */
    public Map<ActionState, Integer> countByState(User user) {
        Map<ActionState, Integer> counts = new EnumMap<>(ActionState.class);
        for (ActionState s : ActionState.values()) {
            counts.put(s, 0);
        }
        for (ClientAction a : getVisibleActions(user)) {
            counts.merge(a.getState(), 1, Integer::sum);
        }
        return counts;
    }
}
