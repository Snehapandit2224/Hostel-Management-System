package com.hms.observer;

/**
 * ============================================================
 * OBSERVER PATTERN (Behavioral) – Step 1: Subject interface
 * ============================================================
 *
 * Any system event that needs to notify listeners implements this.
 * Decouples event producers (services) from consumers (notification senders).
 *
 * PRINCIPLE: OCP – new observer types can be added without touching producers.
 */
public interface HmsEventObserver {

    /**
     * Called by an event producer when a notable state change occurs.
     *
     * @param event  the event type (e.g. "COMPLAINT_RESOLVED")
     * @param payload any contextual data the observer needs (entity IDs, messages, etc.)
     */
    void onEvent(HmsEvent event, Object payload);
}
