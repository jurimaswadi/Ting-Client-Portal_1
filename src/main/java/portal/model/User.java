package portal.model;

import java.util.HashSet;
import java.util.Set;

/**
 * TEMPORARY STUB - the shared-code owner will push the real version.
 * Tasks 3 and CF-03 only need these members from the real User class:
 *   getUserId(), getRole(), hasPermission(String), canAccessProject(String),
 *   and the constants RESPOND_ACTION and UPLOAD_FILE.
 * Delete this file once the team's real User is in main.
 */
public class User {

    public static final String RESPOND_ACTION = "RESPOND_ACTION";
    public static final String UPLOAD_FILE = "UPLOAD_FILE";

    private final String userId;
    private final String name;
    private final Role role;
    private final String organizationName;
    private final Set<String> projectIds = new HashSet<>();

    public User(String userId, String name, Role role, String organizationName, Set<String> projectIds) {
        this.userId = userId;
        this.name = name;
        this.role = role;
        this.organizationName = organizationName;
        if (projectIds != null) {
            this.projectIds.addAll(projectIds);
        }
    }

    /** Viewers are read-only; Contributors and Project Owners can respond to actions. */
    public boolean hasPermission(String action) {
        if (RESPOND_ACTION.equals(action)) {
            return role == Role.CONTRIBUTOR || role == Role.PROJECT_OWNER;
        }
        if (UPLOAD_FILE.equals(action)) {
            return role == Role.CONTRIBUTOR || role == Role.PROJECT_OWNER;
        }
        return false;
    }

    public boolean canAccessProject(String projectId) {
        return projectIds.contains(projectId);
    }

    public String getUserId() { return userId; }
    public String getName() { return name; }
    public Role getRole() { return role; }
    public String getOrganizationName() { return organizationName; }
}
