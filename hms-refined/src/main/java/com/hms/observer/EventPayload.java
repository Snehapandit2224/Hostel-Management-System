package com.hms.observer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Typed payload carried by every HmsEvent.
 * Observers cast / inspect the fields they need.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventPayload {

    /** Primary entity ID (complaint id, application id, etc.) */
    private Long entityId;

    /** The user who should receive the notification */
    private Long recipientId;

    /** Optional secondary recipient (e.g. warden also notified) */
    private Long secondaryRecipientId;

    /** Human-readable message for the notification body */
    private String message;

    /** Entity type string ("COMPLAINT", "APPLICATION", "TASK", etc.) */
    private String referenceType;
}
