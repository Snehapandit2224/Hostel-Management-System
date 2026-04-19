package com.hms.observer;

import com.hms.entity.Notification;
import com.hms.entity.User;
import com.hms.repository.NotificationRepository;
import com.hms.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

/**
 * ============================================================
 * OBSERVER PATTERN – Concrete Observer
 * ============================================================
 *
 * Listens to all HmsEvents and persists a Notification record.
 * In a real system, this could also send email/SMS/push.
 *
 * Registered with EventPublisher at startup via @PostConstruct.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationObserver implements HmsEventObserver {

    private final EventPublisher eventPublisher;
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    /** Self-register with the publisher at startup */
    @PostConstruct
    public void init() {
        eventPublisher.register(this);
        log.info("[Observer] NotificationObserver registered with EventPublisher.");
    }

    /** Maps HmsEvent → (title, NotificationType) */
    private static final Map<HmsEvent, String[]> EVENT_META = Map.ofEntries(
            Map.entry(HmsEvent.APPLICATION_SUBMITTED,  new String[]{"Application Submitted",  "APPLICATION_UPDATE"}),
            Map.entry(HmsEvent.APPLICATION_APPROVED,   new String[]{"Application Approved",   "APPLICATION_UPDATE"}),
            Map.entry(HmsEvent.APPLICATION_REJECTED,   new String[]{"Application Rejected",   "APPLICATION_UPDATE"}),
            Map.entry(HmsEvent.APPLICATION_WAITLISTED, new String[]{"Application Waitlisted", "APPLICATION_UPDATE"}),
            Map.entry(HmsEvent.ROOM_ALLOCATED,         new String[]{"Room Allocated",         "ROOM_ALLOCATED"}),
            Map.entry(HmsEvent.BED_ALLOCATED,          new String[]{"Bed Allocated",          "BED_ALLOCATED"}),
            Map.entry(HmsEvent.PAYMENT_SUCCESS,        new String[]{"Payment Successful",     "PAYMENT_SUCCESS"}),
            Map.entry(HmsEvent.PAYMENT_FAILED,         new String[]{"Payment Failed",         "PAYMENT_FAILED"}),
            Map.entry(HmsEvent.PAYMENT_VERIFIED,       new String[]{"Payment Verified",       "PAYMENT_VERIFIED"}),
            Map.entry(HmsEvent.FEE_DUE_GENERATED,      new String[]{"Fee Due",                "FEE_DUE"}),
            Map.entry(HmsEvent.COMPLAINT_RAISED,       new String[]{"Complaint Raised",       "COMPLAINT_UPDATE"}),
            Map.entry(HmsEvent.COMPLAINT_VALIDATED,    new String[]{"Complaint Validated",    "COMPLAINT_UPDATE"}),
            Map.entry(HmsEvent.COMPLAINT_REJECTED,     new String[]{"Complaint Rejected",     "COMPLAINT_UPDATE"}),
            Map.entry(HmsEvent.COMPLAINT_ASSIGNED,     new String[]{"Complaint Assigned",     "COMPLAINT_UPDATE"}),
            Map.entry(HmsEvent.TASK_CREATED,           new String[]{"Task Assigned to You",   "TASK_ASSIGNED"}),
            Map.entry(HmsEvent.TASK_ACKNOWLEDGED,      new String[]{"Task Acknowledged",      "TASK_UPDATE"}),
            Map.entry(HmsEvent.TASK_IN_PROGRESS,       new String[]{"Task In Progress",       "TASK_UPDATE"}),
            Map.entry(HmsEvent.TASK_COMPLETED,         new String[]{"Task Completed",         "TASK_UPDATE"}),
            Map.entry(HmsEvent.TASK_REOPENED,          new String[]{"Task Reopened",          "TASK_UPDATE"}),
            Map.entry(HmsEvent.BUS_PASS_APPLIED,       new String[]{"Bus Pass Application",   "BUS_PASS_UPDATE"}),
            Map.entry(HmsEvent.BUS_PASS_APPROVED,      new String[]{"Bus Pass Approved",      "BUS_PASS_UPDATE"}),
            Map.entry(HmsEvent.BUS_PASS_REJECTED,      new String[]{"Bus Pass Rejected",      "BUS_PASS_UPDATE"}),
                Map.entry(HmsEvent.BUS_PASS_EXPIRED,       new String[]{"Bus Pass Expired",       "BUS_PASS_UPDATE"}),
                Map.entry(HmsEvent.USER_ACCOUNT_CREATED,   new String[]{"Account Created",         "GENERAL"})
    );

    @Override
    public void onEvent(HmsEvent event, Object rawPayload) {
        if (!(rawPayload instanceof EventPayload payload)) {
            log.warn("[Observer] Unexpected payload type for event {}", event);
            return;
        }

        String[] meta = EVENT_META.getOrDefault(event,
                new String[]{"System Notification", "GENERAL"});

        // Notify primary recipient
        createNotification(payload.getRecipientId(), meta[0],
                payload.getMessage(), meta[1],
                payload.getEntityId(), payload.getReferenceType());

        // Notify secondary recipient if present
        if (payload.getSecondaryRecipientId() != null) {
            createNotification(payload.getSecondaryRecipientId(), meta[0],
                    payload.getMessage(), meta[1],
                    payload.getEntityId(), payload.getReferenceType());
        }
    }

    private void createNotification(Long recipientId, String title, String message,
                                    String typeStr, Long refId, String refType) {
        if (recipientId == null) return;

        Optional<User> userOpt = userRepository.findById(recipientId);
        if (userOpt.isEmpty()) {
            log.warn("[Observer] Recipient {} not found, skipping notification.", recipientId);
            return;
        }

        Notification n = new Notification();
        n.setRecipient(userOpt.get());
        n.setTitle(title);
        n.setMessage(message != null ? message : title);
        n.setType(Notification.NotificationType.valueOf(typeStr));
        n.setReferenceId(refId);
        n.setReferenceType(refType);
        n.setRead(false);

        notificationRepository.save(n);
        log.debug("[Observer] Notification saved for user {}: {}", recipientId, title);
    }
}
