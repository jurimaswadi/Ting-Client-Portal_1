package portal.service;

import portal.model.Project;
import java.util.ArrayList;
import java.util.List;

public class ProjectService {

private List<Project> projects;

public ProjectService() {
projects = new ArrayList<>();

projects.add(new Project(
"P001",
"Client Portal",
"Web Application Development",
"In Progress",
"Implementation",
"The application is currently being developed."
));

projects.add(new Project(
"P002",
"Student Management System",
"Software Development",
"Under Review",
"Testing",
"The system is currently undergoing testing."
));
}

public List<Project> getAllProjects() {
return projects;
}

public Project getProjectById(String projectId) {
for (Project project : projects) {
if (project.getProjectId().equals(projectId)) {
return project;
}
}
return null;
}
}
