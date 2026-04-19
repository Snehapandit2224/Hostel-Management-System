/**
 * Status Badge Utilities
 * Maps all possible status values to shadcn Badge variants for consistent UI styling
 */

import { Badge } from '../components/ui/badge';

type StatusType = 
  // Application statuses
  | 'DRAFT' | 'SUBMITTED' | 'UNDER_REVIEW' | 'APPROVED' | 'REJECTED' | 'WAITLISTED' | 'ROOM_ALLOCATED' | 'COMPLETED'
  // Complaint statuses
  | 'NEW' | 'UNDER_VALIDATION' | 'ASSIGNED' | 'IN_PROGRESS' | 'ON_HOLD' | 'RESOLVED'
  // Payment statuses
  | 'PENDING' | 'PROCESSING' | 'SUCCESS' | 'FAILED' | 'VERIFIED' | 'OVERDUE'
  // Bus Pass statuses
  | 'APPROVED' | 'CANCELLED' | 'EXPIRED'
  // Maintenance Task statuses
  | 'CREATED' | 'NOTIFIED' | 'ACKNOWLEDGED' | 'PARTS_NEEDED' | 'PAUSED' | 'QUALITY_CHECK' | 'COMPLETED' | 'REOPENED'
  // Room statuses
  | 'AVAILABLE' | 'PARTIALLY_OCCUPIED' | 'FULL' | 'UNDER_MAINTENANCE';

interface StatusBadgeConfig {
  label: string;
  variant: 'default' | 'secondary' | 'destructive' | 'outline' | 'success' | 'purple';
}

const statusConfig: Record<StatusType, StatusBadgeConfig> = {
  // Application statuses
  DRAFT: { label: 'Draft', variant: 'secondary' },
  SUBMITTED: { label: 'Submitted', variant: 'outline' },
  UNDER_REVIEW: { label: 'Under Review', variant: 'default' },
  APPROVED: { label: 'Approved', variant: 'success' },
  REJECTED: { label: 'Rejected', variant: 'destructive' },
  WAITLISTED: { label: 'Waitlisted', variant: 'outline' },
  ROOM_ALLOCATED: { label: 'Room Allocated', variant: 'purple' },
  COMPLETED: { label: 'Completed', variant: 'success' },

  // Complaint statuses
  NEW: { label: 'New', variant: 'outline' },
  UNDER_VALIDATION: { label: 'Under Validation', variant: 'default' },
  ASSIGNED: { label: 'Assigned', variant: 'default' },
  IN_PROGRESS: { label: 'In Progress', variant: 'default' },
  ON_HOLD: { label: 'On Hold', variant: 'outline' },
  RESOLVED: { label: 'Resolved', variant: 'success' },

  // Payment statuses
  PENDING: { label: 'Pending', variant: 'outline' },
  PROCESSING: { label: 'Processing', variant: 'default' },
  SUCCESS: { label: 'Success', variant: 'success' },
  FAILED: { label: 'Failed', variant: 'destructive' },
  VERIFIED: { label: 'Verified', variant: 'success' },
  OVERDUE: { label: 'Overdue', variant: 'destructive' },

  // Bus Pass statuses
  CANCELLED: { label: 'Cancelled', variant: 'destructive' },
  EXPIRED: { label: 'Expired', variant: 'destructive' },

  // Maintenance Task statuses
  CREATED: { label: 'Created', variant: 'secondary' },
  NOTIFIED: { label: 'Notified', variant: 'outline' },
  ACKNOWLEDGED: { label: 'Acknowledged', variant: 'purple' },
  PARTS_NEEDED: { label: 'Parts Needed', variant: 'outline' },
  PAUSED: { label: 'Paused', variant: 'outline' },
  QUALITY_CHECK: { label: 'Quality Check', variant: 'default' },
  REOPENED: { label: 'Reopened', variant: 'destructive' },

  // Room statuses
  AVAILABLE: { label: 'Available', variant: 'success' },
  PARTIALLY_OCCUPIED: { label: 'Partially Occupied', variant: 'default' },
  FULL: { label: 'Full', variant: 'destructive' },
  UNDER_MAINTENANCE: { label: 'Under Maintenance', variant: 'outline' },
};

export function getStatusBadge(status: string): StatusBadgeConfig {
  return statusConfig[status as StatusType] || { 
    label: status, 
    variant: 'secondary',
  };
}

export function StatusBadge({ status }: { status: string }) {
  const config = getStatusBadge(status);
  return (
    <Badge variant={config.variant} className="px-2.5 py-0.5 text-[11px] font-semibold tracking-wide">
      {config.label}
    </Badge>
  );
}
