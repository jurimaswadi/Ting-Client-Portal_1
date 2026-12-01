package portal.model;

public class Project {

private String projectId;
private String projectName;
private String serviceName;
private String status;
private String currentPhase;
private String clientSummary;

public Project(String projectId, String projectName,
String serviceName, String status,
String currentPhase, String clientSummary) {

this.projectId = projectId;
this.projectName = projectName;
this.serviceName = serviceName;
this.status = status;
this.currentPhase = currentPhase;
this.clientSummary = clientSummary;
}

public String getProjectId() {
return projectId;
}

public String getProjectName() {
return projectName;
}

public String getServiceName() {
return serviceName;
}

public String getStatus() {
return status;
}

public String getCurrentPhase() {
return currentPhase;
}

public String getClientSummary() {
return clientSummary;
}
}