package com.hms.observer;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================
 * OBSERVER PATTERN – Subject / Publisher
 * ============================================================
 *
 * Maintains a list of registered observers and notifies them
 * whenever a domain event occurs.
 *
 * SINGLETON SCOPE: @Component gives it Spring-managed singleton lifecycle.
 * Any service can @Autowired this and call publish().
 *
 * PRINCIPLE: Low Coupling – services never directly call NotificationService;
 * they publish events and observers handle the rest.
 */
@Component
public class EventPublisher {

    private final List<HmsEventObserver> observers = new ArrayList<>();

    /** Register a new observer (called at startup via @PostConstruct in observers) */
    public void register(HmsEventObserver observer) {
        observers.add(observer);
    }

    /** Remove an observer */
    public void deregister(HmsEventObserver observer) {
        observers.remove(observer);
    }

    /**
     * Fire an event to all registered observers.
     *
     * @param event   what happened
     * @param payload context data
     */
    public void publish(HmsEvent event, EventPayload payload) {
        for (HmsEventObserver observer : observers) {
            observer.onEvent(event, payload);
        }
    }
}
