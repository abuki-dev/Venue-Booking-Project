package evbms.service;

import evbms.exception.NotFoundException;
import evbms.model.Notification;
import evbms.model.NotificationType;
import evbms.model.User;
import evbms.repository.InMemoryNotificationRepository;
import evbms.util.AccessGuard;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Creates and manages immediate user notifications (NFR-C4).
 */
public class NotificationService {
    private final InMemoryNotificationRepository notificationRepository;
    private final Clock clock;

    /**
     * Creates a NotificationService.
     *
     * @param notificationRepository notification repository
     * @param clock                  system clock
     */
    public NotificationService(InMemoryNotificationRepository notificationRepository, Clock clock) {
        this.notificationRepository = notificationRepository;
        this.clock = clock;
    }

    /**
     * Sends an immediate notification to a recipient user.
     *
     * @param recipient target user
     * @param type      notification type
     * @param message   message text
     * @return saved Notification
     */
    public Notification notify(User recipient, NotificationType type, String message) {
        if (recipient == null) {
            return null;
        }
        Notification notification = new Notification(
                notificationRepository.nextId(),
                recipient,
                type,
                message,
                LocalDateTime.now(clock));
        notificationRepository.save(notification);
        recipient.addNotification(notification);
        return notification;
    }

    /**
     * Returns all notifications for the acting user.
     *
     * @param actor acting user
     * @return list of notifications
     */
    public List<Notification> getMyNotifications(User actor) {
        AccessGuard.requireAuthenticated(actor);
        List<Notification> result = new ArrayList<>();
        for (Notification n : notificationRepository.findAll()) {
            if (n.getRecipient() != null && actor.getUserId().equals(n.getRecipient().getUserId())) {
                result.add(n);
            }
        }
        return result;
    }

    /**
     * Marks a notification as read.
     *
     * @param actor          acting user
     * @param notificationId notification ID
     */
    public void markAsRead(User actor, String notificationId) {
        AccessGuard.requireAuthenticated(actor);
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new NotFoundException("Notification not found: " + notificationId));
        if (n.getRecipient() != null && actor.getUserId().equals(n.getRecipient().getUserId())) {
            n.markAsRead();
            notificationRepository.save(n);
        }
    }
}
