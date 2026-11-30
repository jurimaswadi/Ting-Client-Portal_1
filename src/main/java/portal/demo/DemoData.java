package portal.demo;

import java.util.Set;

import portal.model.ClientAction;
import portal.model.Role;
import portal.model.User;
import portal.service.ClientActionService;

/** Sample users and actions so the console screen has something to show (Task 3, CF-02). */
public final class DemoData {

    public static final User OWNER = new User("u1", "Sara", Role.PROJECT_OWNER, "Acme", Set.of("P1", "P2"));
    public static final User CONTRIBUTOR = new User("u2", "Noor", Role.CONTRIBUTOR, "Acme", Set.of("P1"));
    public static final User VIEWER = new User("u3", "Lina", Role.VIEWER, "Acme", Set.of("P1"));
    public static final User OUTSIDER = new User("u4", "Omar", Role.CONTRIBUTOR, "Other", Set.of("P9"));

    private DemoData() { }

    public static User[] users() {
        return new User[] { OWNER, CONTRIBUTOR, VIEWER, OUTSIDER };
    }

    public static ClientActionService loadService() {
        ClientActionService service = new ClientActionService();
        service.add(new ClientAction("A1", "P1", "Confirm the project scope", CONTRIBUTOR));
        service.add(new ClientAction("A2", "P1", "Approve the homepage wording", OWNER));
        service.add(new ClientAction("A3", "P2", "Provide the company logo files", OWNER));
        service.add(new ClientAction("A4", "P9", "Sign the data-sharing form", OUTSIDER));
        return service;
    }
}
