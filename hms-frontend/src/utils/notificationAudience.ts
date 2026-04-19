export function getNotificationAudienceLabel(notification: any): string {
  const referenceType = String(notification?.referenceType || '').toUpperCase();

  switch (referenceType) {
    case 'USER':
      return 'Visible to: Newly created user only';
    case 'APPLICATION':
      return 'Visible to: Applicant student and assigned/reviewing warden';
    case 'COMPLAINT':
      return 'Visible to: Complaining student and assigned/reviewing warden';
    case 'TASK':
      return 'Visible to: Assigned maintenance staff, complaining student, and assigned warden';
    case 'FEE':
      return 'Visible to: Student and verifying warden';
    case 'BUS_PASS':
      return 'Visible to: Applicant student and approving admin';
    default:
      return 'Visible to: Relevant role recipients only';
  }
}
