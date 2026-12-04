package portal.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a client-visible deliverable and the review decision for its
 * current version.
 *
 * CF-04 / FR-05:
 * A Project Owner who can access the deliverable's project may approve the
 * current version or request changes. Both decisions require a non-blank
 * explanation.
 *
 * Compatible with the User and Role classes in the supplied starter ZIP.
 */
public class Deliverable {

    public enum ReviewStatus {
        PENDING,
        APPROVED,
        CHANGES_REQUESTED
    }

    private final String deliverableId;
    private final String projectId;
    private final String title;
    private final String kind;

    private String currentVersionId;
    private int currentVersionNumber;
    private LocalDate publishedDate;

    private ReviewStatus reviewStatus;
    private String reviewExplanation;
    private String reviewedByUserId;
    private LocalDateTime reviewedAt;

    public Deliverable(
            String deliverableId,
            String projectId,
            String title,
            String kind,
            String currentVersionId,
            int currentVersionNumber,
            LocalDate publishedDate) {

        this.deliverableId = requireText(deliverableId, "deliverableId");
        this.projectId = requireText(projectId, "projectId");
        this.title = requireText(title, "title");
        this.kind = requireText(kind, "kind");
        this.currentVersionId = requireText(currentVersionId, "currentVersionId");

        if (currentVersionNumber < 1) {
            throw new IllegalArgumentException("Version number must be at least 1.");
        }
        this.currentVersionNumber = currentVersionNumber;
        this.publishedDate = Objects.requireNonNull(publishedDate, "publishedDate");

        this.reviewStatus = ReviewStatus.PENDING;
    }

    /**
     * Approves the deliverable's current version.
     */
    public void approveCurrentVersion(User reviewer, String explanation) {
        recordDecision(reviewer, explanation, ReviewStatus.APPROVED);
    }

    /**
     * Requests changes to the deliverable's current version.
     */
    public void requestChangesOnCurrentVersion(User reviewer, String explanation) {
        recordDecision(reviewer, explanation, ReviewStatus.CHANGES_REQUESTED);
    }

    /**
     * Publishes a newer version and resets its review status.
     * The previous version's review decision is not carried forward.
     */
    public void publishNewVersion(String newVersionId, LocalDate newPublishedDate) {
        this.currentVersionId = requireText(newVersionId, "newVersionId");
        this.currentVersionNumber++;
        this.publishedDate = Objects.requireNonNull(newPublishedDate, "newPublishedDate");

        this.reviewStatus = ReviewStatus.PENDING;
        this.reviewExplanation = null;
        this.reviewedByUserId = null;
        this.reviewedAt = null;
    }

    private void recordDecision(User reviewer, String explanation, ReviewStatus decision) {
        if (reviewer == null) {
            throw new IllegalArgumentException("Reviewer is required.");
        }

        if (reviewer.getRole() != Role.PROJECT_OWNER) {
            throw new SecurityException("Only a Project Owner can review a deliverable.");
        }

        if (!reviewer.canAccessProject(projectId)) {
            throw new SecurityException("The deliverable is unavailable or was not found.");
        }

        String cleanExplanation = requireText(explanation, "explanation");

        this.reviewStatus = decision;
        this.reviewExplanation = cleanExplanation;
        this.reviewedByUserId = reviewer.getUserId();
        this.reviewedAt = LocalDateTime.now();
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank.");
        }
        return value.trim();
    }

    public String getDeliverableId() {
        return deliverableId;
    }

    public String getProjectId() {
        return projectId;
    }

    public String getTitle() {
        return title;
    }

    public String getKind() {
        return kind;
    }

    public String getCurrentVersionId() {
        return currentVersionId;
    }

    public int getCurrentVersionNumber() {
        return currentVersionNumber;
    }

    public LocalDate getPublishedDate() {
        return publishedDate;
    }

    public ReviewStatus getReviewStatus() {
        return reviewStatus;
    }

    public String getReviewExplanation() {
        return reviewExplanation;
    }

    public String getReviewedByUserId() {
        return reviewedByUserId;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    @Override
    public String toString() {
        return "Deliverable{" +
                "deliverableId='" + deliverableId + '\'' +
                ", title='" + title + '\'' +
                ", currentVersionId='" + currentVersionId + '\'' +
                ", currentVersionNumber=" + currentVersionNumber +
                ", reviewStatus=" + reviewStatus +
                '}';
    }
}
