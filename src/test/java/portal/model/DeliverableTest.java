package portal.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DeliverableTest {

    private User owner;
    private User contributor;
    private User viewer;
    private User ownerWithoutProjectAccess;
    private Deliverable deliverable;

    @BeforeEach
    void setUp() {
        owner = new User("u1", "Sara", Role.PROJECT_OWNER, "Acme", Set.of("P1"));
        contributor = new User("u2", "Noor", Role.CONTRIBUTOR, "Acme", Set.of("P1"));
        viewer = new User("u3", "Lina", Role.VIEWER, "Acme", Set.of("P1"));
        ownerWithoutProjectAccess =
                new User("u4", "Omar", Role.PROJECT_OWNER, "Other", Set.of("P9"));

        deliverable = new Deliverable(
                "D1", "P1", "Design Proposal", "PDF",
                "D1-V1", 1, LocalDate.of(2026, 11, 30));
    }

    @Test
    void newDeliverableStartsPending() {
        assertEquals(Deliverable.ReviewStatus.PENDING, deliverable.getReviewStatus());
        assertEquals(1, deliverable.getCurrentVersionNumber());
    }

    @Test
    void projectOwnerCanApproveCurrentVersionWithExplanation() {
        deliverable.approveCurrentVersion(owner, "The current version is approved.");

        assertEquals(Deliverable.ReviewStatus.APPROVED, deliverable.getReviewStatus());
        assertEquals("The current version is approved.", deliverable.getReviewExplanation());
        assertEquals("u1", deliverable.getReviewedByUserId());
        assertNotNull(deliverable.getReviewedAt());
    }

    @Test
    void projectOwnerCanRequestChangesWithExplanation() {
        deliverable.requestChangesOnCurrentVersion(owner, "Please correct the second section.");

        assertEquals(Deliverable.ReviewStatus.CHANGES_REQUESTED, deliverable.getReviewStatus());
        assertEquals("Please correct the second section.", deliverable.getReviewExplanation());
    }

    @Test
    void blankExplanationIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> deliverable.approveCurrentVersion(owner, "   "));
        assertEquals(Deliverable.ReviewStatus.PENDING, deliverable.getReviewStatus());
    }

    @Test
    void viewerCannotReview() {
        assertThrows(SecurityException.class,
                () -> deliverable.approveCurrentVersion(viewer, "Looks good."));
    }

    @Test
    void contributorCannotReview() {
        assertThrows(SecurityException.class,
                () -> deliverable.requestChangesOnCurrentVersion(
                        contributor, "Please revise this."));
    }

    @Test
    void ownerWithoutProjectAccessCannotReview() {
        assertThrows(SecurityException.class,
                () -> deliverable.approveCurrentVersion(
                        ownerWithoutProjectAccess, "Approved."));
    }

    @Test
    void publishingNewVersionResetsReviewToPending() {
        deliverable.approveCurrentVersion(owner, "Approved.");
        deliverable.publishNewVersion("D1-V2", LocalDate.of(2026, 12, 1));

        assertEquals("D1-V2", deliverable.getCurrentVersionId());
        assertEquals(2, deliverable.getCurrentVersionNumber());
        assertEquals(Deliverable.ReviewStatus.PENDING, deliverable.getReviewStatus());
        assertNull(deliverable.getReviewExplanation());
        assertNull(deliverable.getReviewedByUserId());
        assertNull(deliverable.getReviewedAt());
    }
}
