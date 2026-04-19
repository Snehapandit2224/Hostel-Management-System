import React, { useEffect, useState } from 'react';
import { wardenAPI } from '../api/client';
import { useAuthStore } from '../store/authStore';
import { StatusBadge } from '../utils/statusBadges';
import { formatDate } from '../utils/formatters';
import { Alert, AlertDescription, AlertTitle } from '../components/ui/alert';
import { Button } from '../components/ui/button';
import { Spinner } from '../components/ui/spinner';
import { toast } from '../components/ui/toast';
import { FormSelect } from '../components/ui/form-select';
import { Textarea } from '../components/ui/textarea';
import { getNotificationAudienceLabel } from '../utils/notificationAudience';
import { normalizeLatestPaymentRecords } from '../utils/paymentRecords';

const WardenDashboard: React.FC = () => {
  const user = useAuthStore((state) => state.user);
  const [activeTab, setActiveTab] = useState('applications');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  // Data states
  const [applications, setApplications] = useState<any[]>([]);
  const [complaints, setComplaints] = useState<any[]>([]);
  const [payments, setPayments] = useState<any[]>([]);
  const [rooms, setRooms] = useState<any[]>([]);
  const [tasks, setTasks] = useState<any[]>([]);
  const [notifications, setNotifications] = useState<any[]>([]);
  const [staff, setStaff] = useState<any[]>([]);

  // Form states for actions
  const [allocateForm, setAllocateForm] = useState<Record<number, { roomId: number | null; bedId: number | null; overrideRoomType?: boolean }>>({});
  const [roomStatusUpdate, setRoomStatusUpdate] = useState<Record<number, string>>({});
  const [assignForm, setAssignForm] = useState<Record<number, { staffId: number | null }>>({});

  // Eviction modal state
  const [showEvictionModal, setShowEvictionModal] = useState(false);
  const [selectedRoomForEviction, setSelectedRoomForEviction] = useState<any>(null);
  const [occupantsToEvict, setOccupantsToEvict] = useState<any[]>([]);
  const [selectedOccupantId, setSelectedOccupantId] = useState<number | null>(null);
  const [evictionReason, setEvictionReason] = useState('Room status change');
  const [newRoomStatusAfterEviction, setNewRoomStatusAfterEviction] = useState('');

  useEffect(() => {
    fetchData();
  }, [activeTab]);

  useEffect(() => {
    if (error) {
      toast.error(error);
    }
  }, [error]);

  useEffect(() => {
    if (success) {
      toast.success(success);
    }
  }, [success]);

  const fetchData = async () => {
    setLoading(true);
    setError(null);
    try {
      if (activeTab === 'applications') {
        const res = await wardenAPI.getApplications();
        setApplications(res.data.data || []);
        // Fetch rooms for allocation dropdown
        const roomsRes = await wardenAPI.getRooms();
        setRooms(roomsRes.data.data || []);
      } else if (activeTab === 'complaints') {
        const res = await wardenAPI.getComplaints();
        setComplaints(res.data.data || []);
        // Fetch staff for assignment dropdown
        const staffRes = await wardenAPI.getStaff();
        setStaff(staffRes.data.data || []);
      } else if (activeTab === 'payments') {
        const res = await wardenAPI.getAllPayments();
        setPayments(normalizeLatestPaymentRecords(res.data.data || []));
      } else if (activeTab === 'rooms') {
        const res = await wardenAPI.getRooms();
        setRooms(res.data.data || []);
      } else if (activeTab === 'tasks') {
        const res = await wardenAPI.getMaintenanceTasks();
        setTasks(res.data.data || []);
      } else if (activeTab === 'notifications') {
        const res = await wardenAPI.getNotifications();
        setNotifications(res.data.data || []);
      }
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to load data');
    } finally {
      setLoading(false);
    }
  };

  const handleApplicationReview = async (id: number, decision: string) => {
    try {
      setLoading(true);
      const reason = decision === 'REJECTED' ? prompt('Enter rejection reason:') : undefined;
      if (decision === 'REJECTED' && reason === null) {
        setLoading(false);
        return;
      }
      const res = await wardenAPI.reviewApplication(id, decision, undefined, reason);
      setApplications(applications.map((app) => (app.id === id ? res.data.data : app)));
      setSuccess(`Application ${decision.toLowerCase()}`);
      setTimeout(() => setSuccess(null), 3000);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to review application');
    } finally {
      setLoading(false);
    }
  };

  const handleRoomAllocation = async (appId: number) => {
    const form = allocateForm[appId];
    if (!form || !form.roomId || !form.bedId) {
      setError('Please select both room and bed');
      return;
    }
    try {
      setLoading(true);
      const res = await wardenAPI.allocateRoom(appId, form.roomId, form.bedId);
      setApplications(applications.map((app) => (app.id === appId ? res.data.data : app)));
      setAllocateForm({ ...allocateForm, [appId]: { roomId: null, bedId: null } });
      setSuccess('Room allocated successfully');
      setTimeout(() => setSuccess(null), 3000);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to allocate room');
    } finally {
      setLoading(false);
    }
  };

  const handleComplaintApprove = async (id: number) => {
    try {
      setLoading(true);
      const res = await wardenAPI.validateComplaint(id, 'VALIDATED', undefined, undefined);
      setComplaints(complaints.map((c) => (c.id === id ? res.data.data : c)));
      setSuccess('Complaint approved');
      setTimeout(() => setSuccess(null), 3000);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to approve complaint');
    } finally {
      setLoading(false);
    }
  };

  const handleComplaintReject = async (id: number) => {
    try {
      const reason = prompt('Enter rejection reason:');
      if (reason === null) return;
      if (!reason.trim()) {
        setError('Rejection reason cannot be empty');
        return;
      }
      setLoading(true);
      const res = await wardenAPI.validateComplaint(id, 'REJECTED', undefined, reason);
      setComplaints(complaints.map((c) => (c.id === id ? res.data.data : c)));
      setSuccess('Complaint rejected');
      setTimeout(() => setSuccess(null), 3000);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to reject complaint');
    } finally {
      setLoading(false);
    }
  };

  const handleComplaintAssignment = async (complaintId: number) => {
    const form = assignForm[complaintId];
    if (!form || !form.staffId) {
      setError('Please select a maintenance staff member');
      return;
    }
    try {
      setLoading(true);
      console.log('[Assign] Sending staffId:', form.staffId, 'for complaint:', complaintId);
      const res = await wardenAPI.assignComplaint(complaintId, form.staffId);
      setComplaints(complaints.map((c) => (c.id === complaintId ? res.data.data : c)));
      setAssignForm({ ...assignForm, [complaintId]: { staffId: null } });
      setSuccess('Complaint assigned to maintenance staff');
      setTimeout(() => setSuccess(null), 3000);
    } catch (err: any) {
      console.error('[Assign] Error:', err);
      const errorMsg = err.response?.data?.message || err.message || 'Failed to assign complaint';
      setError(`Failed to assign complaint: ${errorMsg}`);
    } finally {
      setLoading(false);
    }
  };

  const handlePaymentVerification = async (id: number) => {
    try {
      setLoading(true);
      const res = await wardenAPI.verifyPayment(id);
      setPayments(payments.map((p) => (p.id === id ? res.data.data : p)));
      setSuccess('Payment verified');
      setTimeout(() => setSuccess(null), 3000);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to verify payment');
    } finally {
      setLoading(false);
    }
  };

  const handleRoomStatusUpdate = async (roomId: number) => {
    const newStatus = roomStatusUpdate[roomId];
    if (!newStatus) return;

    const currentRoom = rooms.find((r) => r.id === roomId);
    if (!currentRoom) return;

    // If room is FULL and changing to AVAILABLE or PARTIALLY_OCCUPIED, need to evict
    if (currentRoom.status === 'FULL' && ['AVAILABLE', 'PARTIALLY_OCCUPIED'].includes(newStatus)) {
      try {
        setLoading(true);
        // Fetch occupants
        const occupantsRes = await wardenAPI.getOccupants(roomId);
        setOccupantsToEvict(occupantsRes.data.data || []);
        setSelectedRoomForEviction(currentRoom);
        setNewRoomStatusAfterEviction(newStatus);
        setShowEvictionModal(true);
      } catch (err: any) {
        setError('Failed to fetch occupants');
      } finally {
        setLoading(false);
      }
    } else {
      // No eviction needed, just update status
      try {
        setLoading(true);
        const res = await wardenAPI.updateRoomStatus(roomId, newStatus);
        setRooms(rooms.map((r) => (r.id === roomId ? res.data.data : r)));
        setRoomStatusUpdate({ ...roomStatusUpdate, [roomId]: '' });
        setSuccess('Room status updated');
        setTimeout(() => setSuccess(null), 3000);
      } catch (err: any) {
        setError(err.response?.data?.message || 'Failed to update room status');
      } finally {
        setLoading(false);
      }
    }
  };

  const handleEvictOccupant = async () => {
    if (!selectedRoomForEviction || !selectedOccupantId) {
      setError('Please select an occupant to evict');
      return;
    }

    try {
      setLoading(true);
      // Evict the occupant
      const evictRes = await wardenAPI.evictOccupant(selectedRoomForEviction.id, {
        bedId: selectedOccupantId,
        reason: evictionReason,
        newRoomStatus: newRoomStatusAfterEviction,
      });

      // Update room in state
      setRooms(rooms.map((r) => (r.id === selectedRoomForEviction.id ? evictRes.data.data : r)));

      // Refresh applications to reflect the reverted status
      const appsRes = await wardenAPI.getApplications();
      setApplications(appsRes.data.data || []);

      // Reset modal
      setShowEvictionModal(false);
      setSelectedRoomForEviction(null);
      setOccupantsToEvict([]);
      setSelectedOccupantId(null);
      setEvictionReason('Room status change');
      setRoomStatusUpdate({ ...roomStatusUpdate, [selectedRoomForEviction.id]: '' });

      setSuccess(`Occupant evicted and room status updated to ${newRoomStatusAfterEviction}. Application reverted to APPROVED.`);
      setTimeout(() => setSuccess(null), 3000);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to evict occupant');
    } finally {
      setLoading(false);
    }
  };

  const handleMarkNotificationRead = async (id: number) => {
    try {
      await wardenAPI.getNotifications(); // Simple refresh
      setNotifications(notifications.map((n) => (n.id === id ? { ...n, isRead: true } : n)));
    } catch (err: any) {
      setError('Failed to mark notification');
    }
  };

  return (
    <div className="dashboard-shell bg-slate-50">
      <div className="max-w-7xl mx-auto">
        <h1 className="text-2xl font-bold mb-2 text-slate-900">Warden Dashboard</h1>
        <p className="text-slate-600 mb-6">Welcome, {user?.username}</p>

        {/* Tab Navigation */}
        <div className="dashboard-tabstrip">
          {['Applications', 'Complaints', 'Payments', 'Rooms', 'Tasks', 'Notifications'].map((t) => (
            <Button
              key={t}
              onClick={() => setActiveTab(t.toLowerCase())}
              variant={activeTab === t.toLowerCase() ? 'default' : 'ghost'}
              size="sm"
              className="whitespace-nowrap"
            >
              {t}
            </Button>
          ))}
        </div>

        {error && (
          <Alert variant="destructive" className="mb-4">
            <AlertTitle>Action Error</AlertTitle>
            <AlertDescription>{error}</AlertDescription>
          </Alert>
        )}
        {success && (
          <Alert className="mb-4 border-emerald-200 bg-emerald-50 text-emerald-800">
            <AlertTitle>Success</AlertTitle>
            <AlertDescription>{success}</AlertDescription>
          </Alert>
        )}

        <div className="dashboard-frame min-h-[400px]">
          {loading && (
            <div className="p-10 flex flex-col items-center gap-3 text-slate-500">
              <Spinner />
              <p className="text-sm font-medium">Loading dashboard data...</p>
            </div>
          )}

          {/* Applications Tab */}
          {!loading && activeTab === 'applications' && (
            <div className="p-6">
              {applications.length === 0 ? (
                <p className="text-gray-500">No applications found.</p>
              ) : (
                <div className="space-y-4">
                  {applications.map((app) => (
                    <div key={app.id} className="dashboard-card space-y-3">
                      <div className="flex justify-between items-start">
                        <div>
                          <p className="font-bold text-lg">{app.studentName}</p>
                          <p className="text-sm text-gray-600">Preferred Block: {app.preferredBlock}</p>
                          <p className="text-sm text-gray-600">Room Type: {app.preferredRoomType}</p>
                          {app.dues && app.dues > 0 && (
                            <p className="text-sm text-red-600 font-medium mt-1">⚠ Dues: ₹{app.dues}</p>
                          )}
                        </div>
                        <StatusBadge status={app.status} />
                      </div>

                      {/* Review Actions for SUBMITTED/UNDER_REVIEW */}
                      {['SUBMITTED', 'UNDER_REVIEW'].includes(app.status) && (
                        <div className="flex gap-2 pt-2 border-t">
                          <Button
                            onClick={() => handleApplicationReview(app.id, 'APPROVED')}
                            className="bg-green-600 hover:bg-green-700"
                          >
                            Approve
                          </Button>
                          <Button
                            onClick={() => handleApplicationReview(app.id, 'REJECTED')}
                            variant="destructive"
                          >
                            Reject
                          </Button>
                          <Button
                            onClick={() => handleApplicationReview(app.id, 'WAITLISTED')}
                            variant="secondary"
                          >
                            Waitlist
                          </Button>
                        </div>
                      )}

                      {/* Room Allocation for APPROVED/WAITLISTED */}
                      {['APPROVED', 'WAITLISTED'].includes(app.status) && (
                        <div className="bg-blue-50 p-3 rounded space-y-2 border-t pt-3">
                          {app.dues && app.dues > 0 && (
                            <div className="text-sm bg-red-100 text-red-700 p-2 rounded">
                              ⚠ Student cannot be allocated room: Dues: ₹{app.dues} must be paid first
                            </div>
                          )}
                          <p className="text-sm font-medium">Allocate Room & Bed:</p>
                          {(() => {
                            const matchingRooms = rooms.filter((r) => (r.status === 'AVAILABLE' || r.status === 'PARTIALLY_OCCUPIED') && r.roomType === app.preferredRoomType);
                            const alternativeRooms = rooms.filter((r) => (r.status === 'AVAILABLE' || r.status === 'PARTIALLY_OCCUPIED') && r.roomType !== app.preferredRoomType);
                            const showOverride = allocateForm[app.id]?.overrideRoomType;

                            return (
                              <>
                                {matchingRooms.length === 0 && alternativeRooms.length === 0 && (
                                  <div className="text-sm bg-red-100 text-red-700 p-2 rounded">
                                    No rooms available for allocation
                                  </div>
                                )}

                                {matchingRooms.length === 0 && alternativeRooms.length > 0 && !showOverride && (
                                  <div className="text-sm bg-yellow-100 text-yellow-800 p-2 rounded space-y-2">
                                    <p>⚠ No {app.preferredRoomType} rooms available.</p>
                                    <p>Available alternatives:</p>
                                    <ul className="text-xs ml-4 list-disc">
                                      {[...new Set(alternativeRooms.map(r => r.roomType))].map(type => (
                                        <li key={type}>{type} ({alternativeRooms.filter(r => r.roomType === type).length} available)</li>
                                      ))}
                                    </ul>
                                    <Button
                                      onClick={() => setAllocateForm({...allocateForm, [app.id]: {...allocateForm[app.id], overrideRoomType: true}})}
                                      size="sm"
                                      className="bg-yellow-600 hover:bg-yellow-700 text-white"
                                    >
                                      View Alternatives
                                    </Button>
                                  </div>
                                )}

                                <div className="grid grid-cols-3 gap-2">
                                  <FormSelect
                                    value={allocateForm[app.id]?.roomId ? String(allocateForm[app.id]?.roomId) : '__NONE__'}
                                    onValueChange={(value) =>
                                      setAllocateForm({
                                        ...allocateForm,
                                        [app.id]: { ...allocateForm[app.id], roomId: value === '__NONE__' ? null : parseInt(value) || null },
                                      })
                                    }
                                    options={[
                                      { value: '__NONE__', label: 'Select Room' },
                                      ...(showOverride ? alternativeRooms : matchingRooms).map((r) => ({
                                        value: String(r.id),
                                        label: `${r.block}-${r.roomNumber} (${r.roomType})`,
                                      })),
                                    ]}
                                    disabled={app.dues > 0}
                                  />
                                  <FormSelect
                                    value={allocateForm[app.id]?.bedId ? String(allocateForm[app.id]?.bedId) : '__NONE__'}
                                    onValueChange={(value) =>
                                      setAllocateForm({
                                        ...allocateForm,
                                        [app.id]: { ...allocateForm[app.id], bedId: value === '__NONE__' ? null : parseInt(value) || null },
                                      })
                                    }
                                    options={[
                                      { value: '__NONE__', label: 'Select Bed' },
                                      ...((allocateForm[app.id]?.roomId &&
                                        rooms
                                          .find((r) => r.id === allocateForm[app.id]?.roomId)
                                          ?.beds?.filter((b: any) => b.status === 'AVAILABLE')
                                          .map((b: any) => ({ value: String(b.id), label: b.bedLabel }))) || []),
                                    ]}
                                    disabled={app.dues > 0}
                                  />
                                  <Button
                                    onClick={() => handleRoomAllocation(app.id)}
                                    size="sm"
                                    className="bg-blue-600 hover:bg-blue-700 disabled:bg-gray-400 disabled:cursor-not-allowed"
                                    disabled={app.dues > 0}
                                  >
                                    Allocate
                                  </Button>
                                </div>
                                {showOverride && (
                                  <div className="text-xs text-orange-600 bg-orange-50 p-1 rounded">
                                    ⚠ Allocating {rooms.find(r => r.id === allocateForm[app.id]?.roomId)?.roomType} instead of {app.preferredRoomType}
                                  </div>
                                )}
                              </>
                            );
                          })()}
                        </div>
                      )}

                      {app.status === 'ROOM_ALLOCATED' && (
                        <div className="text-sm bg-green-50 p-2 rounded">
                          <p className="text-green-700 font-medium">✓ Room Allocated: {app.allocatedRoomNumber} | Bed: {app.allocatedBedLabel}</p>
                          <p className="text-gray-600 text-xs mt-1">Room Type: {app.allocatedRoomType}</p>
                          {app.allocatedRoomType !== app.preferredRoomType && (
                            <p className="text-orange-600 text-xs mt-1">⚠ Note: Allocated {app.allocatedRoomType} differs from preferred {app.preferredRoomType}</p>
                          )}
                        </div>
                      )}
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {/* Complaints Tab */}
          {!loading && activeTab === 'complaints' && (
            <div className="p-6 space-y-4">
              {complaints.length === 0 ? (
                <p className="text-gray-500">No complaints found.</p>
              ) : (
                complaints.map((comp) => (
                  <div key={comp.id} className="dashboard-card">
                    <div className="flex justify-between items-start mb-3">
                      <div className="flex-1">
                        <p className="font-bold text-lg">{comp.title}</p>
                        <p className="text-sm text-gray-600 mt-1">Filed by: <span className="font-medium">{comp.studentName}</span> (ID: {comp.studentId})</p>
                      </div>
                      <StatusBadge status={comp.status} />
                    </div>
                    
                    <p className="text-sm text-gray-600 mb-3">{comp.description}</p>
                    
                    <div className="grid grid-cols-2 gap-2 text-sm text-gray-600 mb-3 bg-gray-50 p-2 rounded">
                      <div>Category: <span className="font-medium">{comp.category}</span></div>
                      <div>Priority: <span className="font-medium">{comp.priority}</span></div>
                      <div>Location: <span className="font-medium">{comp.location}</span></div>
                      <div>Filed: <span className="font-medium">{formatDate(comp.createdAt)}</span></div>
                    </div>

                    {comp.validatedByName && (
                      <div className="text-sm bg-blue-50 p-2 rounded mb-3 border-l-2 border-blue-400">
                        <p>Validated by: <span className="font-medium">{comp.validatedByName}</span></p>
                        {comp.validatedAt && <p>Validated at: {formatDate(comp.validatedAt)}</p>}
                      </div>
                    )}

                    {comp.rejectionReason && (
                      <div className="text-sm bg-red-50 p-2 rounded mb-3 border-l-2 border-red-400">
                        <p>Rejection Reason: <span className="font-medium">{comp.rejectionReason}</span></p>
                      </div>
                    )}

                    {comp.status === 'NEW' && (
                      <div className="mt-3 flex gap-2 pt-2 border-t">
                        <Button
                          onClick={() => handleComplaintApprove(comp.id)}
                          className="flex-1 bg-green-600 hover:bg-green-700"
                        >
                          ✓ Approve
                        </Button>
                        <Button
                          onClick={() => handleComplaintReject(comp.id)}
                          variant="destructive"
                          className="flex-1"
                        >
                          ✗ Reject
                        </Button>
                      </div>
                    )}

                    {comp.status === 'UNDER_VALIDATION' && (
                      <div className="mt-3 bg-yellow-50 p-3 rounded border border-yellow-200 space-y-2">
                        <p className="text-sm font-medium">Assign to Maintenance Staff:</p>
                        <div className="flex gap-2">
                          <div className="flex-1">
                            <FormSelect
                              value={assignForm[comp.id]?.staffId ? String(assignForm[comp.id]?.staffId) : '__NONE__'}
                              onValueChange={(value) =>
                                setAssignForm({
                                  ...assignForm,
                                  [comp.id]: { staffId: value === '__NONE__' ? null : parseInt(value) || null },
                                })
                              }
                              options={[
                                { value: '__NONE__', label: '-- Select Staff --' },
                                ...staff.map((s) => ({ value: String(s.id), label: `${s.fullName} (${s.specialization})` })),
                              ]}
                            />
                          </div>
                          <Button
                            onClick={() => handleComplaintAssignment(comp.id)}
                            variant="secondary"
                          >
                            Assign
                          </Button>
                        </div>
                      </div>
                    )}
                  </div>
                ))
              )}
            </div>
          )}

          {/* Payments Tab */}
          {!loading && activeTab === 'payments' && (
            <div className="p-6 space-y-4">
              {payments.length === 0 ? (
                <p className="text-gray-500">No payments found.</p>
              ) : (
                <table className="w-full text-sm">
                  <thead className="bg-gray-50 border-b">
                    <tr>
                      <th className="px-4 py-2 text-left">Student</th>
                      <th className="px-4 py-2 text-left">Amount</th>
                      <th className="px-4 py-2 text-left">Status</th>
                      <th className="px-4 py-2 text-right">Action</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y">
                    {payments.map((p) => (
                      <tr key={p.id}>
                        <td className="px-4 py-3">{p.studentName}</td>
                        <td className="px-4 py-3">₹{p.amount}</td>
                        <td className="px-4 py-3">
                          <StatusBadge status={p.status} />
                        </td>
                        <td className="px-4 py-3 text-right">
                          {p.status === 'SUCCESS' && (
                            <Button
                              onClick={() => handlePaymentVerification(p.id)}
                              size="sm"
                              className="bg-green-600 hover:bg-green-700"
                            >
                              Verify
                            </Button>
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              )}
            </div>
          )}

          {/* Rooms Tab */}
          {!loading && activeTab === 'rooms' && (
            <div className="p-6 space-y-4">
              {rooms.length === 0 ? (
                <p className="text-gray-500">No rooms found.</p>
              ) : (
                rooms.map((room) => (
                  <div key={room.id} className="dashboard-card">
                    <div className="flex justify-between items-start">
                      <div>
                        <p className="font-bold">{room.block}-{room.roomNumber}</p>
                        <p className="text-sm text-gray-600">Floor: {room.floor} | Type: {room.roomType}</p>
                      </div>
                      <StatusBadge status={room.status} />
                    </div>
                    <div className="mt-3">
                      <p className="text-sm font-medium mb-2">Beds ({room.beds?.length || 0}):</p>
                      <div className="grid grid-cols-3 gap-2">
                        {room.beds?.map((bed: any) => (
                          <div key={bed.id} className="bg-gray-50 p-2 rounded text-sm text-gray-600">
                            {bed.bedNumber}
                          </div>
                        ))}
                      </div>
                    </div>
                    <div className="mt-3 flex gap-2">
                      <div className="flex-1">
                        <FormSelect
                          value={roomStatusUpdate[room.id] || '__NONE__'}
                          onValueChange={(value) => setRoomStatusUpdate({ ...roomStatusUpdate, [room.id]: value === '__NONE__' ? '' : value })}
                          options={[
                            { value: '__NONE__', label: 'Update Status' },
                            { value: 'AVAILABLE', label: 'Available' },
                            { value: 'PARTIALLY_OCCUPIED', label: 'Partially Occupied' },
                            { value: 'FULL', label: 'Full' },
                            { value: 'UNDER_MAINTENANCE', label: 'Under Maintenance' },
                          ]}
                        />
                      </div>
                      <Button
                        onClick={() => handleRoomStatusUpdate(room.id)}
                        size="sm"
                        className="bg-blue-600 hover:bg-blue-700"
                      >
                        Update
                      </Button>
                    </div>
                  </div>
                ))
              )}
            </div>
          )}

          {/* Tasks Tab */}
          {!loading && activeTab === 'tasks' && (
            <div className="p-6 space-y-4">
              {tasks.length === 0 ? (
                <p className="text-gray-500">No maintenance tasks found.</p>
              ) : (
                tasks.map((task) => (
                  <div key={task.id} className="dashboard-card">
                    <div className="flex justify-between items-start">
                      <div>
                        <p className="font-bold">{task.complaintTitle}</p>
                        <p className="text-sm text-gray-600">Location: {task.location}</p>
                        <p className="text-sm text-gray-600">Assigned to: {task.assignedToName}</p>
                      </div>
                      <StatusBadge status={task.status} />
                    </div>
                  </div>
                ))
              )}
            </div>
          )}

          {/* Notifications Tab */}
          {!loading && activeTab === 'notifications' && (
            <div className="p-6 space-y-3">
              {notifications.length === 0 ? (
                <p className="text-gray-500">No notifications.</p>
              ) : (
                notifications.map((notif) => (
                  <div
                    key={notif.id}
                    className={`p-3 rounded border ${notif.isRead ? 'bg-gray-50 border-gray-200' : 'bg-blue-50 border-blue-200'}`}
                  >
                    <p className="text-sm">{notif.message}</p>
                    <p className="text-[11px] text-slate-500 mt-1">{getNotificationAudienceLabel(notif)}</p>
                    {!notif.isRead && (
                      <Button
                        onClick={() => handleMarkNotificationRead(notif.id)}
                        variant="link"
                        size="sm"
                        className="px-0"
                      >
                        Mark as read
                      </Button>
                    )}
                  </div>
                ))
              )}
            </div>
          )}
        </div>

        {/* Eviction Modal */}
        {showEvictionModal && (
          <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
            <div className="bg-white rounded-lg shadow-lg max-w-md w-full mx-4 p-6 space-y-4">
              <h2 className="text-xl font-bold text-gray-900">Evict Occupant</h2>
              <p className="text-sm text-gray-600">
                Room <strong>{selectedRoomForEviction?.block}-{selectedRoomForEviction?.roomNumber}</strong> is currently FULL.
                You need to evict one occupant to change the room status to <strong>{newRoomStatusAfterEviction}</strong>.
              </p>

              <div className="space-y-2">
                <label className="block text-sm font-medium text-gray-700">Select Occupant to Evict:</label>
                <FormSelect
                  value={selectedOccupantId ? String(selectedOccupantId) : ''}
                  onValueChange={(value) => setSelectedOccupantId(Number(value))}
                  placeholder="Choose an occupant..."
                  options={occupantsToEvict.map((occupant) => ({
                    value: String(occupant.bedId),
                    label: `${occupant.studentName} (Bed: ${occupant.bedLabel})`,
                  }))}
                />
              </div>

              <div className="space-y-2">
                <label className="block text-sm font-medium text-gray-700">Reason for Eviction:</label>
                <Textarea
                  value={evictionReason}
                  onChange={(e) => setEvictionReason(e.target.value)}
                  rows={3}
                  placeholder="Reason for evicting this occupant"
                />
              </div>

              <div className="flex gap-2 justify-end">
                <Button
                  onClick={() => {
                    setShowEvictionModal(false);
                    setSelectedOccupantId(null);
                    setEvictionReason('Room status change');
                  }}
                  variant="outline"
                >
                  Cancel
                </Button>
                <Button
                  onClick={handleEvictOccupant}
                  disabled={!selectedOccupantId || loading}
                  variant="destructive"
                  className="disabled:bg-gray-400"
                >
                  {loading ? 'Evicting...' : 'Evict & Update Status'}
                </Button>
              </div>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default WardenDashboard;
