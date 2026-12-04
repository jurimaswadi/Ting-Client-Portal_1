package portal.ui;

import portal.model.Project;
import portal.service.ProjectService;

public class ProjectConsole {

public static void main(String[] args) {

ProjectService projectService = new ProjectService();

System.out.println("======================================");
System.out.println(" CLIENT PORTAL");
System.out.println(" PROJECTS");
System.out.println("======================================");

for (Project project : projectService.getAllProjects()) {

System.out.println("\n--------------------------------------");
System.out.println("PROJECT CARD");
System.out.println("--------------------------------------");

System.out.println("Project ID: " + project.getProjectId());
System.out.println("Project Name: " + project.getProjectName());
System.out.println("Service: " + project.getServiceName());
System.out.println("Status: " + project.getStatus());
System.out.println("Current Phase: " + project.getCurrentPhase());

System.out.println("\nProject Summary:");
System.out.println(project.getClientSummary());

System.out.println("--------------------------------------");
}
}
}
