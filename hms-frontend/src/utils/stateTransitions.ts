/**
 * State Transition Definitions
 * Defines all valid state machine transitions for each entity type
 * Used to validate and filter available actions in the UI
 */

type ApplicationState = 'DRAFT' | 'SUBMITTED' | 'UNDER_REVIEW' | 'APPROVED' | 'REJECTED' | 'WAITLISTED' | 'ROOM_ALLOCATED' | 'COMPLETED';
type ComplaintState = 'NEW' | 'UNDER_VALIDATION' | 'ASSIGNED' | 'IN_PROGRESS' | 'ON_HOLD' | 'RESOLVED' | 'REJECTED';
type PaymentState = 'PENDING' | 'PROCESSING' | 'SUCCESS' | 'FAILED' | 'VERIFIED' | 'OVERDUE';
type MaintenanceTaskState = 'CREATED' | 'NOTIFIED' | 'ACKNOWLEDGED' | 'IN_PROGRESS' | 'PARTS_NEEDED' | 'PAUSED' | 'QUALITY_CHECK' | 'COMPLETED' | 'REOPENED';
type RoomState = 'AVAILABLE' | 'PARTIALLY_OCCUPIED' | 'FULL' | 'UNDER_MAINTENANCE';

export const applicationTransitions: Record<ApplicationState, ApplicationState[]> = {
  DRAFT: ['SUBMITTED'],
  SUBMITTED: ['UNDER_REVIEW'],
  UNDER_REVIEW: ['APPROVED', 'REJECTED', 'WAITLISTED'],
  APPROVED: ['ROOM_ALLOCATED'],
  REJECTED: ['SUBMITTED'], // reapply
  WAITLISTED: ['APPROVED'],
  ROOM_ALLOCATED: ['COMPLETED'],
  COMPLETED: [],
};

export const complaintTransitions: Record<ComplaintState, ComplaintState[]> = {
  NEW: ['UNDER_VALIDATION'],
  UNDER_VALIDATION: ['ASSIGNED', 'REJECTED'],
  ASSIGNED: ['IN_PROGRESS'],
  IN_PROGRESS: ['ON_HOLD', 'RESOLVED'],
  ON_HOLD: ['IN_PROGRESS'],
  RESOLVED: [],
  REJECTED: [],
};

export const paymentTransitions: Record<PaymentState, PaymentState[]> = {
  PENDING: ['PROCESSING'],
  PROCESSING: ['SUCCESS', 'FAILED'],
  SUCCESS: ['VERIFIED'],
  FAILED: ['PROCESSING'], // retry
  VERIFIED: [],
  OVERDUE: ['PROCESSING'],
};

export const maintenanceTaskTransitions: Record<MaintenanceTaskState, MaintenanceTaskState[]> = {
  CREATED: ['NOTIFIED', 'ACKNOWLEDGED'],
  NOTIFIED: ['ACKNOWLEDGED'],
  ACKNOWLEDGED: ['IN_PROGRESS'],
  IN_PROGRESS: ['PARTS_NEEDED', 'PAUSED', 'QUALITY_CHECK'],
  PARTS_NEEDED: ['IN_PROGRESS'],
  PAUSED: ['IN_PROGRESS'],
  QUALITY_CHECK: ['COMPLETED', 'REOPENED'],
  COMPLETED: [],
  REOPENED: ['IN_PROGRESS'],
};

export const roomTransitions: Record<RoomState, RoomState[]> = {
  AVAILABLE: ['PARTIALLY_OCCUPIED', 'UNDER_MAINTENANCE'],
  PARTIALLY_OCCUPIED: ['FULL', 'AVAILABLE', 'UNDER_MAINTENANCE'],
  FULL: ['PARTIALLY_OCCUPIED', 'UNDER_MAINTENANCE'],
  UNDER_MAINTENANCE: ['AVAILABLE', 'PARTIALLY_OCCUPIED'],
};

export function getValidNextStates<T extends string>(
  currentState: T,
  transitions: Record<T, T[]>
): T[] {
  return transitions[currentState] || [];
}

export function isValidTransition<T extends string>(
  currentState: T,
  nextState: T,
  transitions: Record<T, T[]>
): boolean {
  return getValidNextStates(currentState, transitions).includes(nextState);
}
