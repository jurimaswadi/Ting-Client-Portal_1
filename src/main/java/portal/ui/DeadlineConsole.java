package portal.ui;

import portal.model.Milestone;
import portal.model.Role;
import portal.model.User;
import portal.service.DeadlineService;

import java.util.Set;

public class DeadlineConsole {

    public static void main(String[] args) {

        DeadlineService service = new DeadlineService();

        User client = new User(
                "U001",
                "Sara",
                Role.PROJECT_OWNER,
                "Acme",
                Set.of("P001", "P002")
        );

        System.out.println("====================================");
        System.out.println("         TING CLIENT PORTAL");
        System.out.println("       Deadlines & Milestones");
        System.out.println("====================================");
        System.out.println("Welcome, " + client.getName());

        displayProject(service, client, "P001",
                "Client Portal");

        displayProject(service, client, "P002",
                "Student Management System");
    }

    private static void displayProject(
            DeadlineService service, User client,
            String projectId, String projectName) {

        System.out.println("\n------------------------------------");
        System.out.println("PROJECT CARD");
        System.out.println("------------------------------------");

        System.out.println("Project ID: " + projectId);
        System.out.println("Project Name: " + projectName);

        System.out.println("Target Date: "
                + service.getTargetDate(client, projectId));

        System.out.println("Completed Milestones: "
                + service.getCompletedMilestones(client, projectId)
                + "/" + service.getTotalMilestones(client, projectId));

        System.out.println("\nPROJECT TIMELINE:");

        for (Milestone milestone :
                service.getTimeline(client, projectId)) {

            String status = milestone.isCompleted()
                    ? "Completed" : "Pending";

            System.out.println(
                    milestone.getName() + " | "
                            + milestone.getDueDate() + " | "
                            + status
            );
        }

        System.out.println("------------------------------------");
    }
}