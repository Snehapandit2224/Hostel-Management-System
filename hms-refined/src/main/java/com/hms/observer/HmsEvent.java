package com.hms.observer;

/**
 * All observable system events.
 * Producers fire these; observers react to whichever they care about.
 */
public enum HmsEvent {

    // Hostel Application
    APPLICATION_SUBMITTED,
    APPLICATION_APPROVED,
    APPLICATION_REJECTED,
    APPLICATION_WAITLISTED,

    // Room & Bed Allocation
    ROOM_ALLOCATED,
    BED_ALLOCATED,
    ROOM_DEALLOCATED,

    // Fee Payment
    FEE_DUE_GENERATED,
    PAYMENT_INITIATED,
    PAYMENT_SUCCESS,
    PAYMENT_FAILED,
    PAYMENT_VERIFIED,

    // Complaint
    COMPLAINT_RAISED,
    COMPLAINT_VALIDATED,
    COMPLAINT_REJECTED,
    COMPLAINT_ASSIGNED,

    // Maintenance Task
    TASK_CREATED,
    TASK_ACKNOWLEDGED,
    TASK_IN_PROGRESS,
    TASK_ON_HOLD,
    TASK_QUALITY_CHECK,
    TASK_COMPLETED,
    TASK_REOPENED,

    // Bus Pass
    BUS_PASS_APPLIED,
    BUS_PASS_APPROVED,
    BUS_PASS_REJECTED,
    BUS_PASS_EXPIRED,

    // User lifecycle
    USER_ACCOUNT_CREATED
}
