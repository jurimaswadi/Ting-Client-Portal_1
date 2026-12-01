package portal.service;

/** Thrown when a client-action operation fails. The UI shows getError() mapped to a localized message. */
public class ActionException extends RuntimeException {

    private final ActionError error;

    public ActionException(ActionError error) {
        super(error.getDefaultMessage());
        this.error = error;
    }

    public ActionError getError() {
        return error;
    }
}
