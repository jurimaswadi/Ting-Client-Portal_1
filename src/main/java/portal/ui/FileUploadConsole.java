package portal.ui;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

import portal.demo.DemoData;
import portal.model.FileUpload;
import portal.model.User;
import portal.service.FileException;
import portal.service.FileUploadService;

/** Text screen for CF-03 / FR-06: select a real file, see name/type/size, remove or reselect, then submit. */
public class FileUploadConsole {

    public static void main(String[] args) {
        FileUploadService service = new FileUploadService();
        User[] users = DemoData.users();
        Scanner in = new Scanner(System.in);
        for (int i = 0; i < users.length; i++) {
            System.out.println((i + 1) + ") " + users[i].getName() + " (" + users[i].getRole() + ")");
        }
        int n = Math.max(1, Math.min(users.length, parse(ask(in, "Log in as number: "))));
        User me = users[n - 1];
        FileUpload current = null;

        while (true) {
            System.out.println("\nSelected: " + (current == null ? "(no file selected)" : current));
            System.out.println("1) Select file  2) Remove  3) Reselect  4) Submit  5) List project files  0) Exit");
            String option = ask(in, "Choose: ");
            try {
                switch (option) {
                    case "1": current = pick(service, me, ask(in, "File path: ")); break;
                    case "2": need(current).remove(); break;
                    case "3": reselect(need(current), ask(in, "File path: ")); break;
                    case "4":
                        String project = ask(in, "Project id: ");
                        System.out.println("Submitted: " + service.submit(me, project, need(current)));
                        break;
                    case "5":
                        String p = ask(in, "Project id: ");
                        service.getFilesForProject(me, p).forEach(f -> System.out.println("  " + f.getFileId() + " " + f));
                        break;
                    case "0": return;
                    default: System.out.println("Please choose 0-5.");
                }
            } catch (FileException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (java.io.IOException e) {
                System.out.println("Could not read that file.");
            }
        }
    }

    private static FileUpload pick(FileUploadService s, User me, String path) throws java.io.IOException {
        return s.select(me, Path.of(path).getFileName().toString(), Files.readAllBytes(Path.of(path)));
    }

    private static void reselect(FileUpload u, String path) throws java.io.IOException {
        u.reselect(Path.of(path).getFileName().toString(), Files.readAllBytes(Path.of(path)));
    }

    private static FileUpload need(FileUpload u) {
        if (u == null) {
            throw new FileException(portal.service.FileError.NO_FILE);
        }
        return u;
    }

    private static int parse(String s) {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return 1; }
    }

    private static String ask(Scanner in, String prompt) {
        System.out.print(prompt);
        return in.hasNextLine() ? in.nextLine().trim() : "0";
    }
}
