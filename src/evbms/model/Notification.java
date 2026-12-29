package evbms.model;

import evbms.util.Validator;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a notification delivered to a user.
 */
public class Notification {
    private String notificationId;
    private User recipient;
    private NotificationType type;
    private String message;
    private boolean read;
    private LocalDateTime createdAt;

    /**
     * Default no-arg constructor.
     */
    public Notification() {
    }

    /**
     * Full constructor.
     *
     * @param notificationId unique notification ID
     * @param recipient      recipient user
     * @param type           notification type
     * @param message        message text
     * @param createdAt      creation timestamp
     */
    public Notification(String notificationId, User recipient, NotificationType type,
            String message, LocalDateTime createdAt) {
        setNotificationId(notificationId);
        this.recipient = recipient;
        this.type = type == null ? NotificationType.GENERAL : type;
        setMessage(message);
        this.createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
    }

    /**
     * Marks this notification as read.
     */
    public void markAsRead() {
        this.read = true;
    }

    public String getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(String notificationId) {
        this.notificationId = Validator.requireNonBlank(notificationId, "Notification ID");
    }

    public User getRecipient() {
        return recipient;
    }

    public void setRecipient(User recipient) {
        this.recipient = recipient;
    }

    public NotificationType getType() {
        return type;
    }

    public void setType(NotificationType type) {
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = Validator.requireNonBlank(message, "Notification message");
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Notification)) {
            return false;
        }
        Notification that = (Notification) o;
        return Objects.equals(notificationId, that.notificationId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(notificationId);
    }

    @Override
    public String toString() {
        return "Notification{id='" + notificationId + "', type=" + type + ", read=" + read
                + ", message='" + message + "'}";
    }
}
