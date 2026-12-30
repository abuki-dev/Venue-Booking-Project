package evbms.service;

import evbms.exception.AccessDeniedException;
import evbms.exception.NotFoundException;
import evbms.model.IssueType;
import evbms.model.NotificationType;
import evbms.model.Role;
import evbms.model.Staff;
import evbms.model.User;
import evbms.model.Venue;
import evbms.model.VenueIssue;
import evbms.repository.InMemoryVenueIssueRepository;
import evbms.repository.InMemoryVenueRepository;
import evbms.util.AccessGuard;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages staff venue issue reporting and manager responses (STF-19..24).
 */
public class IssueService {
    private final InMemoryVenueIssueRepository issueRepository;
    private final InMemoryVenueRepository venueRepository;
    private final NotificationService notificationService;
    private final ActivityLogService activityLogService;
    private final Clock clock;

    /**
     * Creates an IssueService.
     *
     * @param issueRepository     issue repository
     * @param venueRepository     venue repository
     * @param notificationService notification service
     * @param activityLogService  activity log service
     * @param clock               system clock
     */
    public IssueService(InMemoryVenueIssueRepository issueRepository,
            InMemoryVenueRepository venueRepository,
            NotificationService notificationService,
            ActivityLogService activityLogService,
            Clock clock) {
        this.issueRepository = issueRepository;
        this.venueRepository = venueRepository;
        this.notificationService = notificationService;
        this.activityLogService = activityLogService;
        this.clock = clock;
    }

    /**
     * Staff reports a venue issue (STF-19..22).
     *
     * @param actor       acting staff
     * @param venueId     venue ID
     * @param type        issue type
     * @param description issue description
     * @param photos      optional photo filenames
     * @return created VenueIssue
     */
    public VenueIssue reportIssue(User actor, String venueId, IssueType type, String description, List<String> photos) {
        AccessGuard.requireRole(actor, Role.STAFF);
        Staff staff = (Staff) actor;
        Venue venue = venueRepository.findById(venueId)
                .orElseThrow(() -> new NotFoundException("Venue not found: " + venueId));
        if (staff.getAssignedVenue() == null || !venue.getVenueId().equals(staff.getAssignedVenue().getVenueId())) {
            throw new AccessDeniedException("You can only report issues for your assigned venue.");
        }
        VenueIssue issue = staff.reportIssue(venue, type, description, photos);
        issue.setIssueId(issueRepository.nextId());
        issue.setCreatedAt(LocalDateTime.now(clock));
        issueRepository.save(issue);
        notificationService.notify(venue.getManager(), NotificationType.ISSUE,
                "New issue (" + issue.getIssueId() + ") reported at " + venue.getName() + ": " + description);
        activityLogService.log(actor, "Reported issue " + issue.getIssueId() + " at " + venue.getName());
        return issue;
    }

    /**
     * Manager responds to a venue issue (STF-24).
     *
     * @param actor   acting manager
     * @param issueId issue ID
     * @param reply   reply text
     * @return updated VenueIssue
     */
    public VenueIssue respondToIssue(User actor, String issueId, String reply) {
        VenueIssue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new NotFoundException("Issue not found: " + issueId));
        AccessGuard.requireVenueManager(actor, issue.getVenue());
        issue.respond(reply);
        issueRepository.save(issue);
        notificationService.notify(issue.getStaff(), NotificationType.ISSUE,
                "Manager responded to issue " + issueId + ": " + reply);
        activityLogService.log(actor, "Responded to issue " + issueId);
        return issue;
    }

    /**
     * Returns issues reported by the acting staff member (STF-23).
     *
     * @param actor acting staff
     * @return list of issues
     */
    public List<VenueIssue> getMyIssues(User actor) {
        AccessGuard.requireRole(actor, Role.STAFF);
        List<VenueIssue> result = new ArrayList<>();
        for (VenueIssue issue : issueRepository.findAll()) {
            if (issue.getStaff() != null && actor.getUserId().equals(issue.getStaff().getUserId())) {
                result.add(issue);
            }
        }
        return result;
    }

    /**
     * Returns issues for a manager's venues.
     *
     * @param actor acting manager
     * @return list of issues
     */
    public List<VenueIssue> getIssuesForManager(User actor) {
        AccessGuard.requireRole(actor, Role.MANAGER);
        List<VenueIssue> result = new ArrayList<>();
        for (VenueIssue issue : issueRepository.findAll()) {
            if (issue.getVenue() != null && issue.getVenue().getManager() != null
                    && actor.getUserId().equals(issue.getVenue().getManager().getUserId())) {
                result.add(issue);
            }
        }
        return result;
    }
}
