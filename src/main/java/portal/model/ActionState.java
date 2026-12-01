package portal.model;

/**
 * The four states a client action can be in (FR-03).
 * The labels are only English defaults; the UI should translate using labelKey
 * (Arabic is the default language, NFR-03).
 */
public enum ActionState {
    PENDING("Pending", "action.state.pending"),
    SUBMITTED("Submitted", "action.state.submitted"),
    ACCEPTED("Accepted", "action.state.accepted"),
    CHANGES_REQUESTED("Changes requested", "action.state.changesRequested");

    private final String label;
    private final String labelKey;

    ActionState(String label, String labelKey) {
        this.label = label;
        this.labelKey = labelKey;
    }

    public String getLabel() {
        return label;
    }

    public String getLabelKey() {
        return labelKey;
    }

    /** True when the client still has to respond (used for the home summary, FR-04). */
    public boolean needsClientResponse() {
        return this == PENDING || this == CHANGES_REQUESTED;
    }

    /**
     * Allowed moves:
     * PENDING -> SUBMITTED
     * SUBMITTED -> ACCEPTED or CHANGES_REQUESTED
     * CHANGES_REQUESTED -> SUBMITTED (client answers again)
     * ACCEPTED -> nothing (final)
     */
    public boolean canMoveTo(ActionState next) {
        switch (this) {
            case PENDING:
                return next == SUBMITTED;
            case SUBMITTED:
                return next == ACCEPTED || next == CHANGES_REQUESTED;
            case CHANGES_REQUESTED:
                return next == SUBMITTED;
            default:
                return false;
        }
    }
}
