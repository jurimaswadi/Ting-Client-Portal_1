package portal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import portal.model.ActionState;
import portal.model.ClientAction;
import portal.model.Role;
import portal.model.User;

/** CF-02 extra checks: project filter, counts, state rules, trimming. */
class ClientActionServiceMoreTest {

    private User owner;
    private ClientActionService service;

    @BeforeEach
    void setUp() {
        owner = new User("u1", "Sara", Role.PROJECT_OWNER, "Acme", Set.of("P1", "P2"));
        service = new ClientActionService();
        service.add(new ClientAction("A1", "P1", "one", owner));
        service.add(new ClientAction("A2", "P2", "two", owner));
    }

    @Test
    void projectFilterReturnsOnlyThatProject() {
        assertEquals(1, service.getVisibleActionsForProject(owner, "P1").size());
        assertTrue(service.getVisibleActionsForProject(owner, "P9").isEmpty());
    }

    @Test
    void countByStateStartsAllPendingAndUpdates() {
        assertEquals(2, service.countByState(owner).get(ActionState.PENDING));
        service.respond(owner, "A1", "ok");
        assertEquals(1, service.countByState(owner).get(ActionState.PENDING));
        assertEquals(1, service.countByState(owner).get(ActionState.SUBMITTED));
        assertEquals(0, service.countByState(owner).get(ActionState.ACCEPTED));
    }

    @Test
    void reviewingUnknownActionIsNotFound() {
        assertEquals(ActionError.NOT_FOUND,
                assertThrows(ActionException.class, () -> service.reviewAction("NOPE", true)).getError());
    }

    @Test
    void nullUserIsNotPermittedAndSeesNothing() {
        ClientAction a = service.getAction(owner, "A1");
        assertEquals(ActionError.NOT_PERMITTED,
                assertThrows(ActionException.class, () -> a.respond(null, "x")).getError());
        assertTrue(service.getVisibleActions(null).isEmpty());
    }

    @Test
    void responseTextIsTrimmed() {
        service.respond(owner, "A1", "  hello  ");
        assertEquals("hello", service.getAction(owner, "A1").getResponseText());
    }

    @Test
    void updateStateRejectsNullAndIllegalMoves() {
        ClientAction a = service.getAction(owner, "A1");
        assertEquals(ActionError.INVALID_STATE,
                assertThrows(ActionException.class, () -> a.updateState(null)).getError());
        assertEquals(ActionError.INVALID_STATE,
                assertThrows(ActionException.class, () -> a.updateState(ActionState.ACCEPTED)).getError());
    }

    @Test
    void transitionTableMatchesFR03() {
        assertTrue(ActionState.PENDING.canMoveTo(ActionState.SUBMITTED));
        assertFalse(ActionState.PENDING.canMoveTo(ActionState.ACCEPTED));
        assertTrue(ActionState.SUBMITTED.canMoveTo(ActionState.ACCEPTED));
        assertTrue(ActionState.SUBMITTED.canMoveTo(ActionState.CHANGES_REQUESTED));
        assertTrue(ActionState.CHANGES_REQUESTED.canMoveTo(ActionState.SUBMITTED));
        for (ActionState s : ActionState.values()) {
            assertFalse(ActionState.ACCEPTED.canMoveTo(s));
        }
    }
}
