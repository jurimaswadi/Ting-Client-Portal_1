package portal.service;

/**
 * Every way a client-action operation can fail (NFR-08: one distinct,
 * non-leaking message per failure). messageKey is what the localized
 * ErrorMapper should look up; defaultMessage is an English fallback.
 */
public enum ActionError {
    NOT_FOUND("error.action.notFound", "This action is unavailable or was not found."),
    NOT_PERMITTED("error.action.notPermitted", "You do not have permission to do this."),
    NOT_ASSIGNED("error.action.notAssigned", "This action is not assigned to you."),
    BLANK_RESPONSE("error.action.blankResponse", "Please write a response before submitting."),
    INVALID_STATE("error.action.invalidState", "This action cannot be changed in its current state.");

    private final String messageKey;
    private final String defaultMessage;

    ActionError(String messageKey, String defaultMessage) {
        this.messageKey = messageKey;
        this.defaultMessage = defaultMessage;
    }

    public String getMessageKey() { return messageKey; }
    public String getDefaultMessage() { return defaultMessage; }
}
