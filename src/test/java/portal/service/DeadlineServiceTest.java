package portal.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import portal.demo.DemoData;
import portal.model.Milestone;
import portal.model.Role;
import portal.model.User;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DeadlineServiceTest {

    private DeadlineService service;
    private User owner;

    @BeforeEach
    void setUp() {
        service = new DeadlineService();

        owner = new User(
                "U001", "Sara",
                Role.PROJECT_OWNER,
                "Acme",
                Set.of("P1", "P2")
        );
    }

    @Test
    void testProjectDeadline() {
        assertEquals(
                LocalDate.of(2026, 12, 20),
                service.getTargetDate(owner, "P1")
        );

        assertEquals(
                LocalDate.of(2026, 12, 25),
                service.getTargetDate(owner, "P2")
        );
    }

    @Test
    void testProjectTimeline() {
        List<Milestone> timeline =
                service.getTimeline(owner, "P1");

        assertEquals(4, timeline.size());
        assertEquals("Requirements",
                timeline.get(0).getName());
        assertEquals("Design",
                timeline.get(1).getName());
        assertEquals("Implementation",
                timeline.get(2).getName());
        assertEquals("Final Delivery",
                timeline.get(3).getName());
    }

    @Test
    void testMilestoneDueDate() {
        Milestone milestone =
                service.getTimeline(owner, "P1").get(0);

        assertEquals(
                LocalDate.of(2026, 10, 20),
                milestone.getDueDate()
        );
    }

    @Test
    void testMilestoneCompletionStatus() {
        List<Milestone> timeline =
                service.getTimeline(owner, "P1");

        assertTrue(timeline.get(0).isCompleted());
        assertTrue(timeline.get(1).isCompleted());
        assertFalse(timeline.get(2).isCompleted());
        assertFalse(timeline.get(3).isCompleted());
    }

    @Test
    void testCompletedMilestoneCount() {
        assertEquals(2,
                service.getCompletedMilestones(owner, "P1"));

        assertEquals(2,
                service.getCompletedMilestones(owner, "P2"));
    }

    @Test
    void testTotalMilestoneCount() {
        assertEquals(4,
                service.getTotalMilestones(owner, "P1"));

        assertEquals(3,
                service.getTotalMilestones(owner, "P2"));
    }

    @Test
    void testAuthorizedViewerAccess() {
        User viewer = new User(
                "U002", "Lina",
                Role.VIEWER, "Acme",
                Set.of("P1")
        );

        assertEquals(
                LocalDate.of(2026, 12, 20),
                service.getTargetDate(viewer, "P1")
        );

        assertEquals(4,
                service.getTimeline(viewer, "P1").size());
    }

    @Test
    void testUnauthorizedProjectAccess() {
        User outsider = new User(
                "U003", "Omar",
                Role.CONTRIBUTOR, "Other",
                Set.of("P999")
        );

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> service.getTargetDate(outsider, "P1")
        );

        assertEquals("error.project.notFound",
                error.getMessage());
    }

    @Test
    void testInvalidProjectId() {
        User client = new User(
                "U004", "Noor",
                Role.PROJECT_OWNER, "Acme",
                Set.of("P999")
        );

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> service.getTimeline(client, "P999")
        );

        assertEquals("error.project.notFound",
                error.getMessage());
    }
    @Test
    void testSharedDemoUserAccess() {
        assertEquals(
                LocalDate.of(2026, 12, 20),
                service.getTargetDate(DemoData.OWNER, "P1")
        );

        assertEquals(
                LocalDate.of(2026, 12, 25),
                service.getTargetDate(DemoData.OWNER, "P2")
        );

        assertEquals(2,
                service.getCompletedMilestones(
                        DemoData.OWNER, "P1"));

        assertEquals(2,
                service.getCompletedMilestones(
                        DemoData.OWNER, "P2"));
    }

}