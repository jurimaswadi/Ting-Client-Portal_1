package portal.service;

import org.junit.jupiter.api.Test;
import portal.model.Project;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProjectServiceTest {

private final ProjectService projectService = new ProjectService();

@Test
void testRetrieveAllProjects() {
List<Project> projects = projectService.getAllProjects();

assertNotNull(projects);
assertFalse(projects.isEmpty());
}

@Test
void testRetrieveProjectByValidId() {
Project project = projectService.getProjectById("P1");

assertNotNull(project);
assertEquals("P1", project.getProjectId());
}

@Test
void testRetrieveProjectByInvalidId() {
Project project = projectService.getProjectById("P999");

assertNull(project);
}

@Test
void testProjectName() {
Project project = projectService.getProjectById("P1");

assertEquals("Client Portal", project.getProjectName());
}

@Test
void testServiceName() {
Project project = projectService.getProjectById("P1");

assertEquals("Web Application Development", project.getServiceName());
}

@Test
void testProjectStatus() {
Project project = projectService.getProjectById("P1");

assertEquals("In Progress", project.getStatus());
}

@Test
void testCurrentPhase() {
Project project = projectService.getProjectById("P1");

assertEquals("Implementation", project.getCurrentPhase());
}

@Test
void testClientSummary() {
Project project = projectService.getProjectById("P1");

assertNotNull(project.getClientSummary());
assertFalse(project.getClientSummary().isEmpty());
}
}
