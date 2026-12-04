package portal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import portal.model.ActionState;
import portal.model.ClientAction;
import portal.model.Role;
import portal.model.User;

/** CF-02: client actions and status updates (record the results; anything not run = "not run"). */
class ClientActionServiceTest {

    private User owner;
    private User contributor;
    private User viewer;
    private User outsider;
    private ClientActionService service;

    @BeforeEach
    void setUp() {
        owner = new User("u1", "Sara", Role.PROJECT_OWNER, "Acme", Set.of("P1"));
        contributor = new User("u2", "Noor", Role.CONTRIBUTOR, "Acme", Set.of("P1"));
        viewer = new User("u3", "Lina", Role.VIEWER, "Acme", Set.of("P1"));
        outsider = new User("u4", "Omar", Role.CONTRIBUTOR, "Other", Set.of("P9"));
        service = new ClientActionService();
        service.add(new ClientAction("A1", "P1", "Confirm scope", contributor));
    }

    private ActionError errorOf(Runnable r) {
        return assertThrows(ActionException.class, r::run).getError();
    }

    @Test
    void newActionIsPending() {
        assertEquals(ActionState.PENDING, service.getAction(contributor, "A1").getState());
    }

    @Test
    void assignedContributorCanRespond() {
        service.respond(contributor, "A1", "Looks good");
        assertEquals(ActionState.SUBMITTED, service.getAction(contributor, "A1").getState());
    }

    @Test
    void viewerCannotRespond() {
        assertEquals(ActionError.NOT_PERMITTED, errorOf(() -> service.respond(viewer, "A1", "x")));
    }

    @Test
    void unassignedUserCannotRespond() {
        assertEquals(ActionError.NOT_ASSIGNED, errorOf(() -> service.respond(owner, "A1", "x")));
    }

    @Test
    void blankResponseIsRejected() {
        assertEquals(ActionError.BLANK_RESPONSE, errorOf(() -> service.respond(contributor, "A1", "   ")));
        assertEquals(ActionState.PENDING, service.getAction(contributor, "A1").getState());
    }

    @Test
    void cannotRespondTwiceWhileSubmitted() {
        service.respond(contributor, "A1", "first");
        assertEquals(ActionError.INVALID_STATE, errorOf(() -> service.respond(contributor, "A1", "second")));
    }

    @Test
    void changesRequestedAllowsAnotherResponse() {
        service.respond(contributor, "A1", "first");
        service.reviewAction("A1", false);
        assertEquals(ActionState.CHANGES_REQUESTED, service.getAction(contributor, "A1").getState());
        service.respond(contributor, "A1", "fixed");
        assertEquals(ActionState.SUBMITTED, service.getAction(contributor, "A1").getState());
    }

    @Test
    void acceptedIsFinal() {
        service.respond(contributor, "A1", "ok");
        service.reviewAction("A1", true);
        assertEquals(ActionState.ACCEPTED, service.getAction(contributor, "A1").getState());
        assertEquals(ActionError.INVALID_STATE, errorOf(() -> service.reviewAction("A1", false)));
    }

    @Test
    void cannotReviewAPendingAction() {
        assertEquals(ActionError.INVALID_STATE, errorOf(() -> service.reviewAction("A1", true)));
    }

    @Test
    void outsiderGetsGenericNotFound() {
        assertEquals(ActionError.NOT_FOUND, errorOf(() -> service.getAction(outsider, "A1")));
        assertEquals(ActionError.NOT_FOUND, errorOf(() -> service.getAction(outsider, "NOPE")));
        assertTrue(service.getVisibleActions(outsider).isEmpty());
    }

    @Test
    void viewerCanSeeActionsOfTheirProject() {
        assertEquals(1, service.getVisibleActions(viewer).size());
    }

    @Test
    void homeSummaryListsOnlyActionsNeedingMyResponse() {
        assertEquals(1, service.getActionsNeedingResponse(contributor).size());
        service.respond(contributor, "A1", "done");
        assertTrue(service.getActionsNeedingResponse(contributor).isEmpty());
    }
}
