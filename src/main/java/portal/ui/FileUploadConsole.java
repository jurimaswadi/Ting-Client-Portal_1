package portal.ui;

import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Scanner;
import java.util.Set;

import portal.model.FileUpload;
import portal.model.Role;
import portal.model.User;
import portal.service.FileError;
import portal.service.FileException;
import portal.service.FileUploadService;

/**
 * Text screen for CF-03 / FR-06: select a real file, see name/type/size,
 * remove or reselect it, then submit. Uses its own fictional demo users,
 * so it does not depend on the other tasks.
 * Run main() from the IDE and type the path of a file WITHOUT quotes.
 */
public class FileUploadConsole {

    private static final User[] USERS = {
            new User("u1", "Sara", Role.PROJECT_OWNER, "Acme", Set.of("P1", "P2")),
            new User("u2", "Noor", Role.CONTRIBUTOR, "Acme", Set.of("P1")),
            new User("u3", "Lina", Role.VIEWER, "Acme", Set.of("P1")),
            new User("u4", "Omar", Role.CONTRIBUTOR, "Other", Set.of("P9")),
    };

    public static void main(String[] args) {
        FileUploadService service = new FileUploadService();
        Scanner in = new Scanner(System.in);
        for (int i = 0; i < USERS.length; i++) {
            System.out.println((i + 1) + ") " + USERS[i].getName() + " (" + USERS[i].getRole() + ")");
        }
        int n = Math.max(1, Math.min(USERS.length, parse(ask(in, "Log in as number: "))));
        User me = USERS[n - 1];
        System.out.println("Logged in as " + me.getName() + " (" + me.getRole() + ")");
        FileUpload current = null;

        while (true) {
            System.out.println("\nSelected: " + (current == null ? "(no file selected)" : current));
            System.out.println("1) Select file  2) Remove  3) Reselect  4) Submit  5) List project files  0) Exit");
            String option = ask(in, "Choose: ");
            try {
                switch (option) {
                    case "1": {
                        String path = ask(in, "File path: ");
                        current = service.select(me, nameOf(path), bytesOf(path));
                        break;
                    }
                    case "2": need(current).remove(); break;
                    case "3": {
                        String path = ask(in, "File path: ");
                        need(current).reselect(nameOf(path), bytesOf(path));
                        break;
                    }
                    case "4": {
                        String project = ask(in, "Project id: ");
                        System.out.println("Submitted: " + service.submit(me, project, need(current)));
                        break;
                    }
                    case "5": {
                        String project = ask(in, "Project id: ");
                        service.getFilesForProject(me, project)
                                .forEach(f -> System.out.println("  " + f.getFileId() + " " + f));
                        break;
                    }
                    case "0": return;
                    default: System.out.println("Please choose 0-5.");
                }
            } catch (FileException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (java.io.IOException | InvalidPathException e) {
                System.out.println("Could not read that file. Check the path (no quotes).");
            }
        }
    }

    private static String nameOf(String path) {
        return Path.of(path).getFileName().toString();
    }

    private static byte[] bytesOf(String path) throws java.io.IOException {
        return Files.readAllBytes(Path.of(path));
    }

    private static FileUpload need(FileUpload u) {
        if (u == null) {
            throw new FileException(FileError.NO_FILE);
        }
        return u;
    }

    private static int parse(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    /** Reads one line; removes any quotes (Windows "Copy as path" adds them). */
    private static String ask(Scanner in, String prompt) {
        System.out.print(prompt);
        return in.hasNextLine() ? in.nextLine().trim().replace("\"", "") : "0";
    }
}
