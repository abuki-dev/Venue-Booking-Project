package evbms.model;

import evbms.exception.ValidationException;
import evbms.util.Validator;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents a venue issue reported by a staff member.
 */
public class VenueIssue {
    private String issueId;
    private IssueType type;
    private String description;
    private IssueStatus status = IssueStatus.OPEN;
    private List<String> photos = new ArrayList<>();
    private String reply;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime respondedAt;
    private Venue venue;
    private Staff staff;

    /**
     * Default no-arg constructor.
     */
    public VenueIssue() {
    }

    /**
     * Full constructor.
     *
     * @param issueId     unique issue ID
     * @param type        issue type
     * @param description issue description
     * @param venue       target venue
     * @param staff       reporting staff
     * @param createdAt   creation timestamp
     */
    public VenueIssue(String issueId, IssueType type, String description, Venue venue,
            Staff staff, LocalDateTime createdAt) {
        setIssueId(issueId);
        this.type = type;
        setDescription(description);
        this.venue = venue;
        this.staff = staff;
        this.createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
        validate();
    }

    /**
     * Validates that issue type and description are present (STF-19/20).
     */
    public void validate() {
        if (type == null) {
            throw new ValidationException("Issue type is required.");
        }
        Validator.requireNonBlank(description, "Issue description");
    }

    /**
     * Records a manager response to this issue.
     *
     * @param reply non-blank reply text
     */
    public void respond(String reply) {
        this.reply = Validator.requireNonBlank(reply, "Issue reply");
        this.status = IssueStatus.RESPONDED;
        this.respondedAt = LocalDateTime.now();
    }

    /**
     * Marks this issue as resolved.
     */
    public void resolve() {
        this.status = IssueStatus.RESOLVED;
    }

    public String getIssueId() {
        return issueId;
    }

    public void setIssueId(String issueId) {
        this.issueId = Validator.requireNonBlank(issueId, "Issue ID");
    }

    public IssueType getType() {
        return type;
    }

    public void setType(IssueType type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = Validator.requireNonBlank(description, "Issue description");
    }

    public IssueStatus getStatus() {
        return status;
    }

    public void setStatus(IssueStatus status) {
        this.status = status;
    }

    public List<String> getPhotos() {
        return Collections.unmodifiableList(photos);
    }

    public void setPhotos(List<String> photos) {
        this.photos = photos == null ? new ArrayList<>() : new ArrayList<>(photos);
    }

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getRespondedAt() {
        return respondedAt;
    }

    public void setRespondedAt(LocalDateTime respondedAt) {
        this.respondedAt = respondedAt;
    }

    public Venue getVenue() {
        return venue;
    }

    public void setVenue(Venue venue) {
        this.venue = venue;
    }

    public Staff getStaff() {
        return staff;
    }

    public void setStaff(Staff staff) {
        this.staff = staff;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof VenueIssue)) {
            return false;
        }
        VenueIssue that = (VenueIssue) o;
        return Objects.equals(issueId, that.issueId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(issueId);
    }

    @Override
    public String toString() {
        return "VenueIssue{issueId='" + issueId + "', type=" + type + ", status=" + status
                + ", description='" + description + "'}";
    }
}
