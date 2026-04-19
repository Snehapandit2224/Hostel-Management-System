import { useEffect, useState } from 'react';
import { useAuthStore } from '../store/authStore';
import { studentAPI } from '../api/client';
import { StatusBadge } from '../utils/statusBadges';
import { formatDate, formatCurrency } from '../utils/formatters';
import { Alert, AlertDescription, AlertTitle } from '../components/ui/alert';
import { Button } from '../components/ui/button';
import { Card, CardContent } from '../components/ui/card';
import { Input } from '../components/ui/input';
import { Textarea } from '../components/ui/textarea';
import { Spinner } from '../components/ui/spinner';
import { FormSelect } from '../components/ui/form-select';
import { getNotificationAudienceLabel } from '../utils/notificationAudience';
import { normalizeLatestPaymentRecords } from '../utils/paymentRecords';

export default function StudentDashboard() {
  const user = useAuthStore((state) => state.user);
  const [activeTab, setActiveTab] = useState('applications');
  
  // Data states
  const [applications, setApplications] = useState<any[]>([]);
  const [availableRooms, setAvailableRooms] = useState<any[]>([]);
  const [fees, setFees] = useState<any[]>([]);
  const [complaints, setComplaints] = useState<any[]>([]);
  const [busPasses, setBusPasses] = useState<any[]>([]);
  const [notifications, setNotifications] = useState<any[]>([]);
  const [busRoutes, setBusRoutes] = useState<any[]>([]);
  const [routeBuses, setRouteBuses] = useState<any[]>([]);

  // Form states
  const [appFormOpen, setAppFormOpen] = useState(false);
  const [appForm, setAppForm] = useState({ selectedRoomId: '' });
  
  const [feeFormOpen, setFeeFormOpen] = useState(false);
  const [feeForm, setFeeForm] = useState({ paymentId: null as number | null, amount: '', feeType: '', semester: '', paymentMethod: 'CARD', paymentMetadata: '' });
  
  const [complaintFormOpen, setComplaintFormOpen] = useState(false);
  const [complaintForm, setComplaintForm] = useState({
    title: '',
    description: '',
    category: 'OTHER',
    priority: 'MEDIUM',
    location: '',
  });

  const [busPassFormOpen, setBusPassFormOpen] = useState(false);
  const [busPassForm, setBusPassForm] = useState({
    routeId: '',
    busId: '',
    validFrom: '',
    validTo: '',
  });

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [successMsg, setSuccessMsg] = useState('');
  const [submitting, setSubmitting] = useState(false);

  // Load all data
  useEffect(() => {
    loadAllData();
  }, []);

  const loadAllData = async () => {
    try {
      setLoading(true);
      setError('');
      const results = await Promise.allSettled([
        studentAPI.getApplications(),
        studentAPI.getAvailableRooms(),
        studentAPI.getFeePayments(),
        studentAPI.getComplaints(),
        studentAPI.getBusPass(),
        studentAPI.getNotifications(),
        studentAPI.getBusRoutes(),
      ]);

      const [appRes, roomsRes, feesRes, complaintRes, busRes, notifRes, busRoutesRes] = results;

      if (appRes.status === 'fulfilled') {
        setApplications(appRes.value.data.data || []);
      } else {
        setApplications([]);
      }

      if (roomsRes.status === 'fulfilled') {
        setAvailableRooms(roomsRes.value.data.data || []);
      } else {
        setAvailableRooms([]);
      }

      if (feesRes.status === 'fulfilled') {
        setFees(normalizeLatestPaymentRecords(feesRes.value.data.data || []));
      } else {
        setFees([]);
      }

      if (complaintRes.status === 'fulfilled') {
        setComplaints(complaintRes.value.data.data || []);
      } else {
        setComplaints([]);
      }

      if (busRes.status === 'fulfilled') {
        setBusPasses(busRes.value.data.data || []);
      } else {
        setBusPasses([]);
      }

      if (notifRes.status === 'fulfilled') {
        setNotifications(notifRes.value.data.data || []);
      } else {
        setNotifications([]);
      }

      if (busRoutesRes.status === 'fulfilled') {
        setBusRoutes(busRoutesRes.value.data.data || []);
      } else {
        setBusRoutes([]);
      }

      const endpointErrors: string[] = [];
      const labels = ['applications', 'rooms', 'payments', 'complaints', 'bus pass', 'notifications', 'bus routes'];
      results.forEach((r, idx) => {
        if (r.status === 'rejected') {
          const err: any = r.reason;
          const status = err?.response?.status;
          const backendMsg = err?.response?.data?.error || err?.response?.data?.message;
          endpointErrors.push(`${labels[idx]} (${status || 'ERR'}${backendMsg ? `: ${backendMsg}` : ''})`);
        }
      });

      if (endpointErrors.length > 0) {
        setError(`Some sections failed to load: ${endpointErrors.join(', ')}`);
      }
    } catch (err: any) {
      const msg = err.response?.data?.error || err.response?.data?.message || err.message || 'Failed to load data';
      setError(msg);
      console.error('[StudentDashboard]', msg);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    const loadRouteBuses = async () => {
      if (!busPassForm.routeId) {
        setRouteBuses([]);
        return;
      }

      try {
        const res = await studentAPI.getBusesForRoute(Number(busPassForm.routeId));
        setRouteBuses(res.data.data || []);
      } catch {
        setRouteBuses([]);
      }
    };

    loadRouteBuses();
  }, [busPassForm.routeId]);

  // Application submission
  const handleApplicationSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      setSubmitting(true);
      const res = await studentAPI.createApplication({
        selectedRoomId: Number(appForm.selectedRoomId),
      });
      setApplications([...(applications || []), res.data.data]);
      setAppFormOpen(false);
      setAppForm({ selectedRoomId: '' });
      setSuccessMsg('✓ Application created successfully');
      setTimeout(() => setSuccessMsg(''), 3000);
      await loadAllData();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to create application');
    } finally {
      setSubmitting(false);
    }
  };

  // Fee payment submission
  const handleFeeSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      setSubmitting(true);
      const res = await studentAPI.initiatePayment({
        paymentId: feeForm.paymentId,
        amount: parseFloat(feeForm.amount),
        feeType: feeForm.feeType,
        semester: feeForm.semester,
        paymentMethod: feeForm.paymentMethod,
        paymentMetadata: feeForm.paymentMetadata,
      });
      const saved = res.data.data;
      setFees((prev: any[]) => normalizeLatestPaymentRecords([
        ...prev.filter((f: any) => f.id !== saved.id),
        saved,
      ]));
      setFeeFormOpen(false);
      setFeeForm({ paymentId: null, amount: '', feeType: '', semester: '', paymentMethod: 'CARD', paymentMetadata: '' });
      setSuccessMsg('✓ Payment initiated successfully');
      setTimeout(() => setSuccessMsg(''), 3000);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to initiate payment');
    } finally {
      setSubmitting(false);
    }
  };

  // Complaint submission
  const handleComplaintSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      setSubmitting(true);
      const res = await studentAPI.createComplaint(complaintForm);
      setComplaints([...(complaints || []), res.data.data]);
      setComplaintFormOpen(false);
      setComplaintForm({
        title: '',
        description: '',
        category: 'OTHER',
        priority: 'MEDIUM',
        location: '',
      });
      setSuccessMsg('✓ Complaint created successfully');
      setTimeout(() => setSuccessMsg(''), 3000);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to create complaint');
    } finally {
      setSubmitting(false);
    }
  };

  // Bus Pass submission
  const handleBusPassSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      setSubmitting(true);
      const res = await studentAPI.applyForBusPass(busPassForm);
      setBusPasses([...(busPasses || []), res.data.data]);
      setBusPassFormOpen(false);
      setBusPassForm({
        routeId: '',
        busId: '',
        validFrom: '',
        validTo: '',
      });
      setSuccessMsg('✓ Bus pass application created successfully');
      setTimeout(() => setSuccessMsg(''), 3000);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to apply for bus pass');
    } finally {
      setSubmitting(false);
    }
  };

  // Cancel bus pass
  const handleCancelBusPass = async (id: number) => {
    if (!window.confirm('Are you sure you want to cancel this bus pass?')) return;
    try {
      setSubmitting(true);
      await studentAPI.cancelBusPass(id);
      setBusPasses(busPasses.filter((bp: any) => bp.id !== id));
      setSuccessMsg('✓ Bus pass cancelled successfully');
      setTimeout(() => setSuccessMsg(''), 3000);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to cancel bus pass');
    } finally {
      setSubmitting(false);
    }
  };

  // Mark notification as read
  const handleMarkNotificationRead = async (id: number) => {
    try {
      await studentAPI.markNotificationRead(id);
      setNotifications(notifications.map((n: any) => n.id === id ? { ...n, isRead: true } : n));
    } catch (err) {
      console.error('Failed to mark notification as read');
    }
  };

  // Mark all notifications as read
  const handleMarkAllRead = async () => {
    try {
      await studentAPI.markAllNotificationsRead();
      setNotifications(notifications.map((n: any) => ({ ...n, isRead: true })));
      setSuccessMsg('✓ All notifications marked as read');
      setTimeout(() => setSuccessMsg(''), 3000);
    } catch (err) {
      setError('Failed to mark all notifications as read');
    }
  };

  // Retry payment
  const openFeeFormForPayment = (payment: any) => {
    setFeeForm({
      paymentId: payment.id,
      amount: payment.amount.toString(),
      feeType: payment.feeType,
      semester: payment.semester,
      paymentMethod: payment.paymentMethod || 'CARD',
      paymentMetadata: '',
    });
    setFeeFormOpen(true);
    setActiveTab('fees');
  };

  const handleRetryPayment = (payment: any) => {
    openFeeFormForPayment(payment);
  };

  const handlePayPendingFee = (payment: any) => {
    openFeeFormForPayment(payment);
  };

  // Reapply for application
  const handleReapply = () => {
    setAppFormOpen(true);
  };

  const selectedRoom = availableRooms.find((room: any) => String(room.id) === appForm.selectedRoomId);

  if (loading)
    return (
      <div className="py-16 flex flex-col items-center gap-3 text-slate-600">
        <Spinner />
        <p className="text-lg font-medium">Loading your dashboard...</p>
      </div>
    );

  const unreadCount = notifications.filter((n: any) => !n.isRead).length;
  const hasActiveApplication = applications.some((app: any) => 
    app.status !== 'REJECTED' && app.status !== 'COMPLETED'
  );

  return (
    <div className="space-y-6">
      <Card>
        <CardContent className="p-6">
          <h1 className="text-3xl font-bold mb-2">Welcome, {user?.username}!</h1>
          <p className="text-gray-500 text-sm">Role: {user?.role}</p>
        </CardContent>
      </Card>

      {error && (
        <Alert variant="destructive">
          <AlertTitle>Action Error</AlertTitle>
          <AlertDescription>{error}</AlertDescription>
        </Alert>
      )}

      {successMsg && (
        <Alert className="border-emerald-200 bg-emerald-50 text-emerald-800">
          <AlertTitle>Success</AlertTitle>
          <AlertDescription>{successMsg}</AlertDescription>
        </Alert>
      )}

      <div className="dashboard-frame">
        {/* Tabs */}
        <div className="dashboard-tabstrip mb-0 rounded-none rounded-t-xl border-x-0 border-t-0 shadow-none">
          <Button onClick={() => setActiveTab('applications')} variant={activeTab === 'applications' ? 'default' : 'ghost'} size="sm">
            Applications
          </Button>
          <Button onClick={() => setActiveTab('fees')} variant={activeTab === 'fees' ? 'default' : 'ghost'} size="sm">
            Fees
          </Button>
          <Button onClick={() => setActiveTab('complaints')} variant={activeTab === 'complaints' ? 'default' : 'ghost'} size="sm">
            Complaints
          </Button>
          <Button onClick={() => setActiveTab('buspass')} variant={activeTab === 'buspass' ? 'default' : 'ghost'} size="sm">
            Bus Pass
          </Button>
          <Button onClick={() => setActiveTab('notifications')} variant={activeTab === 'notifications' ? 'default' : 'ghost'} size="sm" className="relative">
            Notifications {unreadCount > 0 && <span className="ml-2 bg-red-600 text-white rounded-full w-5 h-5 text-xs flex items-center justify-center">{unreadCount}</span>}
          </Button>
        </div>

        {/* Tab Content */}
        <div className="p-6">
          {/* Applications Tab */}
          {activeTab === 'applications' && (
            <div className="space-y-4">
              <div className="flex justify-between items-center">
                <h2 className="text-xl font-bold">Hostel Applications</h2>
                <Button
                  onClick={() => setAppFormOpen(!appFormOpen)}
                  disabled={hasActiveApplication}
                  variant={hasActiveApplication ? 'secondary' : 'default'}
                >
                  {appFormOpen ? 'Cancel' : 'New Application'}
                </Button>
              </div>

              {appFormOpen && (
                <form onSubmit={handleApplicationSubmit} className="dashboard-form">
                  <FormSelect
                    value={appForm.selectedRoomId || '__NONE__'}
                    onValueChange={(value) => setAppForm({ ...appForm, selectedRoomId: value === '__NONE__' ? '' : value })}
                    options={[
                      { value: '__NONE__', label: 'Select Room' },
                      ...availableRooms.map((room: any) => ({
                        value: String(room.id),
                        label: `${room.roomNumber} | Block ${room.block} | ${room.roomType} | ${formatCurrency(room.allocationFee || 0)} | ${room.availableBeds} beds available`,
                      })),
                    ]}
                  />
                  {selectedRoom && (
                    <div className="rounded border border-blue-200 bg-blue-50 p-3 text-sm text-blue-900">
                      <p className="font-medium">Selected Room: {selectedRoom.roomNumber}</p>
                      <p>Block: {selectedRoom.block}</p>
                      <p>Type: {selectedRoom.roomType}</p>
                      <p>Accommodation Fee: {formatCurrency(selectedRoom.allocationFee || 0)}</p>
                    </div>
                  )}
                  <Button
                    type="submit"
                    disabled={submitting || !appForm.selectedRoomId}
                    className="w-full"
                  >
                    {submitting ? 'Submitting...' : 'Submit Application'}
                  </Button>
                </form>
              )}

              {applications.length === 0 ? (
                <p className="text-gray-500 text-sm">No applications yet.</p>
              ) : (
                <div className="space-y-3">
                  {applications.map((app: any) => (
                    <div key={app.id} className="dashboard-card space-y-2">
                      <div className="flex justify-between items-start">
                        <div>
                          <p className="font-medium">
                            Selected Room: {app.selectedRoomNumber ? `${app.selectedRoomNumber} (${app.selectedRoomType})` : `${app.preferredRoomType} in ${app.preferredBlock}`}
                          </p>
                          <p className="text-sm text-gray-600">Application ID: {app.id}</p>
                          {app.selectedRoomAllocationFee && (
                            <p className="text-sm text-gray-600">Accommodation Fee: {formatCurrency(app.selectedRoomAllocationFee)}</p>
                          )}
                        </div>
                        <StatusBadge status={app.status} />
                      </div>
                      {app.status === 'ROOM_ALLOCATED' && (
                        <div className="bg-green-50 p-3 rounded text-sm">
                          <p className="font-medium text-green-800">✓ Room Allocated</p>
                          <p className="text-green-700">Room: {app.allocatedRoomNumber} | Bed: {app.allocatedBedLabel}</p>
                          <Button
                            onClick={() => setActiveTab('fees')}
                            variant="link"
                            className="mt-2 px-0"
                          >
                            → Pay Hostel Fees
                          </Button>
                        </div>
                      )}
                      {app.status === 'REJECTED' && (
                        <div className="space-y-2">
                          {app.rejectionReason && (
                            <p className="text-sm text-gray-600">Reason: {app.rejectionReason}</p>
                          )}
                          <Button
                            onClick={handleReapply}
                            variant="link"
                            className="px-0"
                          >
                            Re-apply
                          </Button>
                        </div>
                      )}
                      <p className="text-xs text-gray-500">Created: {formatDate(app.createdAt)}</p>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {/* Fees Tab */}
          {activeTab === 'fees' && (
            <div className="space-y-4">
              <div className="flex justify-between items-center">
                <h2 className="text-xl font-bold">Fee Payments</h2>
                <Button
                  onClick={() => setFeeFormOpen(!feeFormOpen)}
                  className="bg-green-600 hover:bg-green-700"
                >
                  {feeFormOpen ? 'Cancel' : 'Pay Fees'}
                </Button>
              </div>

              {feeFormOpen && (
                <form onSubmit={handleFeeSubmit} className="dashboard-form">
                  {feeForm.paymentId && (
                    <p className="text-sm text-blue-700 bg-blue-50 p-2 rounded">
                      Paying existing fee record #{feeForm.paymentId}. This updates the pending due instead of creating a new one.
                    </p>
                  )}
                  <Input
                    type="number"
                    placeholder="Amount"
                    step="0.01"
                    value={feeForm.amount}
                    onChange={(e) => setFeeForm({ ...feeForm, amount: e.target.value })}
                    required
                  />
                  <Input
                    type="text"
                    placeholder="Fee Type (e.g., Hostel, Mess)"
                    value={feeForm.feeType}
                    onChange={(e) => setFeeForm({ ...feeForm, feeType: e.target.value })}
                    required
                  />
                  <Input
                    type="text"
                    placeholder="Semester"
                    value={feeForm.semester}
                    onChange={(e) => setFeeForm({ ...feeForm, semester: e.target.value })}
                    required
                  />
                  <FormSelect
                    value={feeForm.paymentMethod}
                    onValueChange={(value) => setFeeForm({ ...feeForm, paymentMethod: value })}
                    options={[
                      { value: 'CARD', label: 'Credit/Debit Card' },
                      { value: 'UPI', label: 'UPI' },
                      { value: 'NET_BANKING', label: 'Net Banking' },
                      { value: 'RAZORPAY', label: 'Razorpay' },
                    ]}
                  />
                  <Input
                    type="text"
                    placeholder={
                      feeForm.paymentMethod === 'UPI'
                        ? 'UPI ID (e.g., user@bank)'
                        : feeForm.paymentMethod === 'NET_BANKING'
                        ? 'Bank Code'
                        : 'Card Token / Reference'
                    }
                    value={feeForm.paymentMetadata}
                    onChange={(e) => setFeeForm({ ...feeForm, paymentMetadata: e.target.value })}
                    required
                  />
                  <Button
                    type="submit"
                    disabled={submitting}
                    className="w-full bg-green-600 hover:bg-green-700"
                  >
                    {submitting ? 'Processing...' : 'Initiate Payment'}
                  </Button>
                </form>
              )}

              {fees.length === 0 ? (
                <p className="text-gray-500 text-sm">No payment records yet.</p>
              ) : (
                <div className="space-y-3">
                  {fees.map((fee: any) => (
                    <div key={fee.id} className="dashboard-card space-y-2">
                      <div className="flex justify-between items-start">
                        <div>
                          <p className="font-medium">{formatCurrency(fee.amount)} — {fee.feeType}</p>
                          <p className="text-sm text-gray-600">Semester: {fee.semester} | Method: {fee.paymentMethod}</p>
                        </div>
                        <StatusBadge status={fee.status} />
                      </div>
                      {fee.status === 'SUCCESS' && (
                        <p className="text-sm text-yellow-700 bg-yellow-50 p-2 rounded">
                          ⏳ Awaiting Warden Verification
                        </p>
                      )}
                      {fee.status === 'VERIFIED' && (
                        <p className="text-sm text-green-700 bg-green-50 p-2 rounded">
                          ✓ Payment Verified
                        </p>
                      )}
                      {(fee.status === 'PENDING' || fee.status === 'OVERDUE') && (
                        <div className="space-y-2">
                          <p className="text-sm text-amber-700 bg-amber-50 p-2 rounded">
                            Pending due. Please complete payment to clear past dues.
                          </p>
                          <Button
                            onClick={() => handlePayPendingFee(fee)}
                            variant="link"
                            className="px-0"
                          >
                            Pay Pending Fee
                          </Button>
                        </div>
                      )}
                      {(fee.status === 'SUCCESS' || fee.status === 'VERIFIED') && fee.receiptNumber && (
                        <p className="text-sm">Receipt #: <span className="font-medium">{fee.receiptNumber}</span></p>
                      )}
                      {fee.status === 'FAILED' && (
                        <div className="space-y-2">
                          {fee.failureReason && (
                            <p className="text-sm text-red-700 bg-red-50 p-2 rounded">{fee.failureReason}</p>
                          )}
                          <Button
                            onClick={() => handleRetryPayment(fee)}
                            variant="link"
                            className="px-0"
                          >
                            Retry Payment
                          </Button>
                        </div>
                      )}
                      <p className="text-xs text-gray-500">Created: {formatDate(fee.createdAt)}</p>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {/* Complaints Tab */}
          {activeTab === 'complaints' && (
            <div className="space-y-4">
              <div className="flex justify-between items-center">
                <h2 className="text-xl font-bold">Complaints</h2>
                <Button
                  onClick={() => setComplaintFormOpen(!complaintFormOpen)}
                  className="bg-blue-600 hover:bg-blue-700"
                >
                  {complaintFormOpen ? 'Cancel' : 'New Complaint'}
                </Button>
              </div>

              {complaintFormOpen && (
                <form onSubmit={handleComplaintSubmit} className="dashboard-form">
                  <Input
                    type="text"
                    placeholder="Title"
                    value={complaintForm.title}
                    onChange={(e) => setComplaintForm({ ...complaintForm, title: e.target.value })}
                    required
                  />
                  <Textarea
                    placeholder="Description"
                    value={complaintForm.description}
                    onChange={(e) => setComplaintForm({ ...complaintForm, description: e.target.value })}
                    className="h-20"
                    required
                  />
                  <FormSelect
                    value={complaintForm.category}
                    onValueChange={(value) => setComplaintForm({ ...complaintForm, category: value })}
                    options={[
                      { value: 'PLUMBING', label: 'Plumbing' },
                      { value: 'ELECTRICAL', label: 'Electrical' },
                      { value: 'FURNITURE', label: 'Furniture' },
                      { value: 'CLEANLINESS', label: 'Cleanliness' },
                      { value: 'NETWORK', label: 'Network' },
                      { value: 'OTHER', label: 'Other' },
                    ]}
                  />
                  <FormSelect
                    value={complaintForm.priority}
                    onValueChange={(value) => setComplaintForm({ ...complaintForm, priority: value })}
                    options={[
                      { value: 'LOW', label: 'Low' },
                      { value: 'MEDIUM', label: 'Medium' },
                      { value: 'HIGH', label: 'High' },
                      { value: 'URGENT', label: 'Urgent' },
                    ]}
                  />
                  <Input
                    type="text"
                    placeholder="Location"
                    value={complaintForm.location}
                    onChange={(e) => setComplaintForm({ ...complaintForm, location: e.target.value })}
                    required
                  />
                  <Button
                    type="submit"
                    disabled={submitting}
                    className="w-full bg-blue-600 hover:bg-blue-700"
                  >
                    {submitting ? 'Submitting...' : 'Submit Complaint'}
                  </Button>
                </form>
              )}

              {complaints.length === 0 ? (
                <p className="text-gray-500 text-sm">No complaints yet.</p>
              ) : (
                <div className="space-y-3">
                  {complaints.map((complaint: any) => (
                    <div key={complaint.id} className="dashboard-card space-y-2">
                      <div className="flex justify-between items-start">
                        <div>
                          <p className="font-medium">{complaint.title}</p>
                          <p className="text-sm text-gray-600">{complaint.category} | Priority: {complaint.priority}</p>
                          <p className="text-sm text-gray-600">Location: {complaint.location}</p>
                        </div>
                        <StatusBadge status={complaint.status} />
                      </div>
                      <p className="text-sm text-gray-700">{complaint.description}</p>
                      {complaint.status === 'REJECTED' && complaint.rejectionReason && (
                        <p className="text-sm text-red-700 bg-red-50 p-2 rounded">Reason: {complaint.rejectionReason}</p>
                      )}
                      <p className="text-xs text-gray-500">Created: {formatDate(complaint.createdAt)}</p>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {/* Bus Pass Tab */}
          {activeTab === 'buspass' && (
            <div className="space-y-4">
              <div className="flex justify-between items-center">
                <h2 className="text-xl font-bold">Bus Pass</h2>
                <Button
                  onClick={() => setBusPassFormOpen(!busPassFormOpen)}
                  className="bg-blue-600 hover:bg-blue-700"
                >
                  {busPassFormOpen ? 'Cancel' : 'New Bus Pass'}
                </Button>
              </div>

              {busPassFormOpen && (
                <form onSubmit={handleBusPassSubmit} className="dashboard-form">
                  <FormSelect
                    value={busPassForm.routeId || '__NONE__'}
                    onValueChange={(value) => setBusPassForm({ ...busPassForm, routeId: value === '__NONE__' ? '' : value, busId: '' })}
                    options={[
                      { value: '__NONE__', label: 'Select Bus Route' },
                      ...busRoutes.map((route: any) => ({
                        value: String(route.id),
                        label: `${route.routeCode} | ${route.routeName} | ${route.availableBuses} buses available`,
                      })),
                    ]}
                  />
                  <FormSelect
                    value={busPassForm.busId || '__NONE__'}
                    onValueChange={(value) => setBusPassForm({ ...busPassForm, busId: value === '__NONE__' ? '' : value })}
                    options={[
                      { value: '__NONE__', label: busPassForm.routeId ? 'Select Bus' : 'Choose a route first' },
                      ...routeBuses.map((bus: any) => ({
                        value: String(bus.id),
                        label: `${bus.busNumber} | ${bus.availableSeats} seats left | Cap ${bus.capacity}`,
                      })),
                    ]}
                    disabled={!busPassForm.routeId}
                  />
                  {busPassForm.routeId && routeBuses.length === 0 && (
                    <p className="text-sm text-amber-700 bg-amber-50 p-2 rounded">
                      No buses with available seats on this route.
                    </p>
                  )}
                  {busPassForm.busId && (() => {
                    const selectedBus = routeBuses.find((bus: any) => String(bus.id) === busPassForm.busId);
                    return selectedBus ? (
                      <div className="rounded border border-blue-200 bg-blue-50 p-3 text-sm text-blue-900">
                        <p className="font-medium">Selected Bus: {selectedBus.busNumber}</p>
                        <p>Route: {selectedBus.routeCode} | {selectedBus.routeName}</p>
                        <p>Capacity: {selectedBus.capacity} | Available: {selectedBus.availableSeats}</p>
                      </div>
                    ) : null;
                  })()}
                  <Input
                    type="date"
                    value={busPassForm.validFrom}
                    onChange={(e) => setBusPassForm({ ...busPassForm, validFrom: e.target.value })}
                    required
                  />
                  <Input
                    type="date"
                    value={busPassForm.validTo}
                    onChange={(e) => setBusPassForm({ ...busPassForm, validTo: e.target.value })}
                    required
                  />
                  <Button
                    type="submit"
                    disabled={submitting || !busPassForm.routeId || !busPassForm.busId}
                    className="w-full bg-blue-600 hover:bg-blue-700"
                  >
                    {submitting ? 'Submitting...' : 'Apply for Bus Pass'}
                  </Button>
                </form>
              )}

              {busPasses.length === 0 ? (
                <p className="text-gray-500 text-sm">No bus pass applications yet.</p>
              ) : (
                <div className="space-y-3">
                  {busPasses.map((bp: any) => (
                    <div key={bp.id} className="border rounded p-4 space-y-2">
                      <div className="flex justify-between items-start">
                        <div>
                          <p className="font-medium">
                            {bp.busNumber ? `${bp.busNumber} — ` : ''}
                            Route {bp.routeNumber}: {bp.fromStop} → {bp.toStop}
                          </p>
                          {bp.routeName && <p className="text-sm text-gray-600">{bp.routeName}</p>}
                          <p className="text-sm text-gray-600">Valid: {formatDate(bp.validFrom)} to {formatDate(bp.validTo)}</p>
                        </div>
                        <StatusBadge status={bp.status} />
                      </div>
                      {bp.status === 'APPROVED' && (
                        <p className="text-sm font-medium">Pass #: {bp.passNumber}</p>
                      )}
                      {(bp.status === 'PENDING' || bp.status === 'APPROVED') && bp.status !== 'CANCELLED' && (
                        <Button
                          onClick={() => handleCancelBusPass(bp.id)}
                          variant="link"
                          className="text-red-600 hover:text-red-700 px-0"
                        >
                          Cancel Pass
                        </Button>
                      )}
                      <p className="text-xs text-gray-500">Applied: {formatDate(bp.createdAt)}</p>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {/* Notifications Tab */}
          {activeTab === 'notifications' && (
            <div className="space-y-4">
              <div className="flex justify-between items-center">
                <h2 className="text-xl font-bold">Notifications</h2>
                {unreadCount > 0 && (
                  <Button
                    onClick={handleMarkAllRead}
                    variant="ghost"
                    size="sm"
                    className="text-blue-600 hover:text-blue-700"
                  >
                    Mark All Read
                  </Button>
                )}
              </div>

              {notifications.length === 0 ? (
                <p className="text-gray-500 text-sm">No notifications yet.</p>
              ) : (
                <div className="space-y-2">
                  {notifications.map((notif: any) => (
                    <div
                      key={notif.id}
                      className={`border rounded p-4 cursor-pointer hover:bg-gray-50 ${
                        !notif.isRead ? 'bg-blue-50 border-blue-300' : 'bg-white'
                      }`}
                      onClick={() => !notif.isRead && handleMarkNotificationRead(notif.id)}
                    >
                      <div className="flex justify-between items-start">
                        <div className="flex-1">
                          <p className="font-medium">{notif.title}</p>
                          <p className="text-sm text-gray-600">{notif.message}</p>
                          <p className="text-[11px] text-slate-500 mt-1">{getNotificationAudienceLabel(notif)}</p>
                          <p className="text-xs text-gray-500 mt-1">{formatDate(notif.createdAt)}</p>
                        </div>
                        {!notif.isRead && (
                          <div className="w-2 h-2 bg-blue-600 rounded-full mt-1"></div>
                        )}
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
