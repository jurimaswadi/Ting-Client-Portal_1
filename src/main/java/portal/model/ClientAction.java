package portal.model;

import portal.service.ActionError;
import portal.service.ActionException;

/**
 * One thing Ting asks the client to do or confirm (class diagram: ClientAction).
 * An action belongs to a project and is assigned to one user.
 */
public class ClientAction {

    private final String actionId;
    private final String projectId;
    private final String description;
    private final User assignedTo;
    private ActionState state;
    private String responseText; // null until the client responds

    public ClientAction(String actionId, String projectId, String description, User assignedTo) {
        this.actionId = actionId;
        this.projectId = projectId;
        this.description = description;
        this.assignedTo = assignedTo;
        this.state = ActionState.PENDING;
    }

    /**
     * The client answers the action. Checks run in this order:
     * permission, assignment, state, blank text (FR-03, NFR-02).
     * On success the state becomes SUBMITTED.
     */
    public void respond(User user, String text) {
        if (user == null || !user.hasPermission(User.RESPOND_ACTION)) {
            throw new ActionException(ActionError.NOT_PERMITTED);
        }
        if (assignedTo == null || !assignedTo.getUserId().equals(user.getUserId())) {
            throw new ActionException(ActionError.NOT_ASSIGNED);
        }
        if (!state.needsClientResponse()) {
            throw new ActionException(ActionError.INVALID_STATE);
        }
        if (text == null || text.isBlank()) {
            throw new ActionException(ActionError.BLANK_RESPONSE);
        }
        this.responseText = text.trim();
        this.state = ActionState.SUBMITTED;
    }

    /** Moves the action to a new state if the move is allowed. */
    public void updateState(ActionState newState) {
        if (newState == null || !state.canMoveTo(newState)) {
            throw new ActionException(ActionError.INVALID_STATE);
        }
        this.state = newState;
    }

    public String getActionId() { return actionId; }
    public String getProjectId() { return projectId; }
    public String getDescription() { return description; }
    public User getAssignedTo() { return assignedTo; }
    public ActionState getState() { return state; }
    public String getResponseText() { return responseText; }

    @Override
    public String toString() {
        return actionId + " [" + state.getLabel() + "] " + description;
    }
}
