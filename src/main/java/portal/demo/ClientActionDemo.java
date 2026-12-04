package portal.demo;

import java.util.Set;

import portal.model.ClientAction;
import portal.model.Role;
import portal.model.User;
import portal.service.ActionException;
import portal.service.ClientActionService;

/** Quick console check. Run it to see the action life cycle without any UI. */
public class ClientActionDemo {

    public static void main(String[] args) {
        User owner = new User("u1", "Sara", Role.PROJECT_OWNER, "Acme", Set.of("P1"));
        User viewer = new User("u2", "Lina", Role.VIEWER, "Acme", Set.of("P1"));
        User outsider = new User("u3", "Omar", Role.CONTRIBUTOR, "Other", Set.of("P9"));

        ClientActionService service = new ClientActionService();
        service.add(new ClientAction("A1", "P1", "Confirm the project scope", owner));

        System.out.println("Owner sees: " + service.getVisibleActions(owner));
        System.out.println("Pending for home summary: " + service.getActionsNeedingResponse(owner));

        try {
            service.respond(viewer, "A1", "I approve");
        } catch (ActionException e) {
            System.out.println("Viewer blocked -> " + e.getError() + ": " + e.getMessage());
        }
        try {
            service.getAction(outsider, "A1");
        } catch (ActionException e) {
            System.out.println("Outsider -> " + e.getError() + ": " + e.getMessage());
        }

        service.respond(owner, "A1", "Scope confirmed");
        System.out.println("After response: " + service.getAction(owner, "A1"));

        service.reviewAction("A1", false);
        System.out.println("Ting asks for changes: " + service.getAction(owner, "A1"));

        service.respond(owner, "A1", "Updated scope attached");
        service.reviewAction("A1", true);
        System.out.println("Final: " + service.getAction(owner, "A1"));
        System.out.println("Counts: " + service.countByState(owner));
    }
}
