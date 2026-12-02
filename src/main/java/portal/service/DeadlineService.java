package portal.service;

import portal.model.Milestone;
import portal.model.User;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class DeadlineService {

    private final Map<String, LocalDate> deadlines = Map.of(
            "P001", LocalDate.of(2026, 12, 20),
            "P002", LocalDate.of(2026, 12, 25)
    );

    private final Map<String, List<Milestone>> milestones = Map.of(
            "P001", List.of(
                    new Milestone("Requirements",
                            LocalDate.of(2026, 10, 20), true),
                    new Milestone("Design",
                            LocalDate.of(2026, 11, 25), true),
                    new Milestone("Implementation",
                            LocalDate.of(2026, 12, 7), false),
                    new Milestone("Final Delivery",
                            LocalDate.of(2026, 12, 20), false)
            ),
            "P002", List.of(
                    new Milestone("Requirements",
                            LocalDate.of(2026, 10, 25), true),
                    new Milestone("Development",
                            LocalDate.of(2026, 11, 30), true),
                    new Milestone("Testing",
                            LocalDate.of(2026, 12, 15), false)
            )
    );

    private void checkAccess(User user, String projectId) {
        if (user == null || projectId == null
                || !user.canAccessProject(projectId)
                || !deadlines.containsKey(projectId)) {
            throw new IllegalArgumentException(
                    "error.project.notFound");
        }
    }

    public LocalDate getTargetDate(User user, String projectId) {
        checkAccess(user, projectId);
        return deadlines.get(projectId);
    }

    public List<Milestone> getTimeline(User user, String projectId) {
        checkAccess(user, projectId);
        return milestones.get(projectId);
    }

    public int getCompletedMilestones(User user, String projectId) {
        int count = 0;

        for (Milestone milestone : getTimeline(user, projectId)) {
            if (milestone.isCompleted()) {
                count++;
            }
        }

        return count;
    }

    public int getTotalMilestones(User user, String projectId) {
        return getTimeline(user, projectId).size();
    }
}