package portal.ui;

import java.util.List;
import java.util.Scanner;

import portal.demo.DemoData;
import portal.model.ClientAction;
import portal.model.User;
import portal.service.ActionException;
import portal.service.ClientActionService;

/**
 * Simple text screen for CF-02. Pick a demo user, see their actions,
 * respond to one, or pretend to be Ting and accept / ask for changes.
 * Run it with: mvn -q compile exec:java  (or run main() from your IDE).
 */
public class ClientActionConsole {

    public static void main(String[] args) {
        ClientActionService service = DemoData.loadService();
        User[] users = DemoData.users();
        Scanner in = new Scanner(System.in);

        System.out.println("Log in as:");
        for (int i = 0; i < users.length; i++) {
            System.out.println("  " + (i + 1) + ") " + users[i].getName() + " (" + users[i].getRole() + ")");
        }
        int choice = readInt(in, "Number: ", 1, users.length);
        User me = users[choice - 1];

        boolean running = true;
        while (running) {
            System.out.println("\n--- Client actions for " + me.getName() + " ---");
            System.out.println("1) List my visible actions");
            System.out.println("2) Show actions I still need to answer");
            System.out.println("3) Respond to an action");
            System.out.println("4) Ting review (simulated)");
            System.out.println("5) Count by state");
            System.out.println("0) Exit");
            int option = readInt(in, "Choose: ", 0, 5);
            try {
                switch (option) {
                    case 1: print(service.getVisibleActions(me)); break;
                    case 2: print(service.getActionsNeedingResponse(me)); break;
                    case 3:
                        String id = ask(in, "Action id: ");
                        service.respond(me, id, ask(in, "Your response: "));
                        System.out.println("Saved: " + service.getAction(me, id));
                        break;
                    case 4:
                        String rid = ask(in, "Action id: ");
                        boolean accept = ask(in, "Accept? (y/n): ").equalsIgnoreCase("y");
                        service.reviewAction(rid, accept);
                        System.out.println("Updated: " + service.getAction(me, rid));
                        break;
                    case 5: System.out.println(service.countByState(me)); break;
                    default: running = false;
                }
            } catch (ActionException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void print(List<ClientAction> list) {
        if (list.isEmpty()) {
            System.out.println("(nothing to show)");
        }
        for (ClientAction a : list) {
            System.out.println("  " + a);
        }
    }

    private static String ask(Scanner in, String prompt) {
        System.out.print(prompt);
        return in.hasNextLine() ? in.nextLine().trim() : "";
    }

    private static int readInt(Scanner in, String prompt, int min, int max) {
        while (true) {
            String s = ask(in, prompt);
            try {
                int n = Integer.parseInt(s);
                if (n >= min && n <= max) {
                    return n;
                }
            } catch (NumberFormatException ignored) { }
            System.out.println("Please type a number from " + min + " to " + max + ".");
        }
    }
}
