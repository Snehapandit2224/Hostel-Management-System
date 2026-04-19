import React, { useState, useEffect } from "react";
import { adminAPI } from "../api/client";
import { StatusBadge } from "../utils/statusBadges";
import { formatDate, formatCurrency } from "../utils/formatters";
import { Alert, AlertDescription, AlertTitle } from "../components/ui/alert";
import { Button } from "../components/ui/button";
import { Spinner } from "../components/ui/spinner";
import { toast } from "../components/ui/toast";
import { Input } from "../components/ui/input";
import { FormSelect } from "../components/ui/form-select";
import { normalizeLatestPaymentRecords } from "../utils/paymentRecords";

const ROOM_TYPE_CAPACITY: Record<string, number> = {
  SINGLE: 1,
  DOUBLE: 2,
  TRIPLE: 3,
};

const formatRoleLabel = (role?: string) => role ? role.replace(/_/g, " ") : "Select a role";

const AdminDashboard: React.FC = () => {
  const [activeTab, setActiveTab] = useState("applications");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  // Data states
  const [applications, setApplications] = useState<any[]>([]);
  const [busPasses, setBusPasses] = useState<any[]>([]);
  const [busRoutes, setBusRoutes] = useState<any[]>([]);
  const [routeBuses, setRouteBuses] = useState<any[]>([]);
  const [rooms, setRooms] = useState<any[]>([]);
  const [complaints, setComplaints] = useState<any[]>([]);
  const [payments, setPayments] = useState<any[]>([]);
  const [tasks, setTasks] = useState<any[]>([]);
  const [reportsData, setReportsData] = useState<any>(null);

  // Room filters and form
  const [roomFilterBlock, setRoomFilterBlock] = useState("");
  const [roomFilterStatus, setRoomFilterStatus] = useState("");
  const [newRoom, setNewRoom] = useState({ roomNumber: "", block: "", floor: 0, capacity: 2, roomType: "SINGLE" });
  const [newBusRoute, setNewBusRoute] = useState({ routeCode: "", routeName: "", fromStop: "", toStop: "", estimatedDuration: "" });
  const [newBus, setNewBus] = useState({ routeId: "", busNumber: "", capacity: 40 });
  const [selectedBusRouteId, setSelectedBusRouteId] = useState("");
  const [newUser, setNewUser] = useState({
    username: "",
    email: "",
    password: "",
    role: "",
    fullName: "",
    usn: "",
    department: "",
    semester: 1,
    phoneNumber: "",
    parentPhoneNumber: "",
    employeeId: "",
    assignedBlock: "",
    specialization: "",
  });
  const [createdCredentials, setCreatedCredentials] = useState<null | { username: string; password: string; role: string }>(null);

  const [feePeriod, setFeePeriod] = useState("ALL");

  const normalizeReportData = (type: string, raw: any) => {
    if (!raw) return raw;

    if (type === "occupancy") {
      const totalCapacity = raw.totalCapacity ?? raw.totalBeds ?? 0;
      const occupiedBeds = raw.occupiedBeds ?? 0;
      return {
        ...raw,
        totalCapacity,
        occupancyPercent:
          typeof raw.occupancyPercent === "string"
            ? raw.occupancyPercent
            : `${totalCapacity > 0 ? ((occupiedBeds / totalCapacity) * 100).toFixed(1) : "0.0"}%`,
      };
    }

    if (type === "fees") {
      const totalPayments = raw.totalPayments ?? 0;
      const successfulPayments = raw.successfulPayments ?? 0;
      const totalPending = raw.totalPendingAmount ?? raw.totalPending ?? raw.pendingPayments ?? 0;
      const totalFailed = raw.totalFailed ?? raw.failedPayments ?? 0;
      const totalCollected = raw.totalCollected ?? 0;
      const collectionEfficiency =
        raw.collectionEfficiency ??
        (totalPayments > 0 ? (successfulPayments / totalPayments) * 100 : 0);

      return {
        ...raw,
        totalPending,
        totalFailed,
        totalCollected,
        collectionEfficiency,
      };
    }

    if (type === "complaints") {
      const byStatus = raw.byStatus || {};
      const resolvedCount =
        raw.resolvedCount ??
        byStatus.RESOLVED ??
        byStatus.CLOSED ??
        byStatus.COMPLETED ??
        0;

      return {
        ...raw,
        totalCount: raw.totalCount ?? raw.total ?? 0,
        resolvedCount,
        avgResolutionTimeDays: raw.avgResolutionTimeDays ?? 0,
      };
    }

    if (type === "maintenance") {
      const tasksByStaff = raw.tasksByStaff || {};
      const activeTasks = raw.activeTasks ?? raw.inProgress ?? raw.pending ?? 0;
      const completedTasks = raw.completedTasks ?? raw.completed ?? 0;
      const totalTasks = raw.total ?? activeTasks + completedTasks;
      const staffUtilization =
        raw.staffUtilization ??
        (totalTasks > 0 ? ((activeTasks + completedTasks) / totalTasks) * 100 : 0);

      return {
        ...raw,
        tasksByStaff,
        activeTasks,
        completedTasks,
        staffUtilization,
      };
    }

    return raw;
  };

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
      const respSetters: Record<string, Function> = {
        applications: setApplications,
        "bus-passes": setBusPasses,
        "bus-network": setBusRoutes,
        rooms: setRooms,
        complaints: setComplaints,
        payments: setPayments,
        tasks: setTasks,
      };
      
      let res;
      if (activeTab === "applications") res = await adminAPI.getApplications();
      else if (activeTab === "bus-passes") res = await adminAPI.getAllBusPasses();
      else if (activeTab === "bus-network") res = await adminAPI.getBusRoutes();
      else if (activeTab === "rooms") res = await adminAPI.getRooms();
      else if (activeTab === "complaints") res = await adminAPI.getAllComplaints();
      else if (activeTab === "payments") res = await adminAPI.getAllPayments();
      else if (activeTab === "tasks") res = await adminAPI.getAllTasks();

      if (res && respSetters[activeTab]) {
        const payload = activeTab === "payments"
          ? normalizeLatestPaymentRecords(res.data.data || [])
          : res.data.data;
        respSetters[activeTab](payload);
      }
    } catch (err: any) {
      setError("Failed to fetch data: " + (err.response?.data?.message || err.message));
    } finally {
      setLoading(false);
    }
  };

  const handleAction = async (action: () => Promise<any>, successMsg: string) => {
    try {
      setLoading(true);
      await action();
      setSuccess(successMsg);
      fetchData();
      setTimeout(() => setSuccess(null), 3000);
    } catch (err: any) {
      setError(err.response?.data?.message || "Action failed");
    } finally {
      setLoading(false);
    }
  };

  const reviewBusPass = (id: number, decision: string) => {
    const remarks = prompt(`Enter remarks for ${decision}:`);
    if (remarks === null) return;
    handleAction(() => adminAPI.reviewBusPass(id, decision, remarks), `Bus pass ${decision.toLowerCase()} successfully`);
  };

  const createRoom = (e: React.FormEvent) => {
    e.preventDefault();
    const normalizedRoom = {
      ...newRoom,
      capacity: ROOM_TYPE_CAPACITY[newRoom.roomType] ?? newRoom.capacity,
    };
    handleAction(() => adminAPI.createRoom(normalizedRoom), "Room created successfully");
  };

  const createBusRoute = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      setLoading(true);
      const res = await adminAPI.createBusRoute(newBusRoute);
      const createdRoute = res.data.data;
      
      // Reload bus routes
      const routesRes = await adminAPI.getBusRoutes();
      const routes = routesRes.data.data || [];
      setBusRoutes(routes);
      
      // Auto-select the newly created route
      if (createdRoute && createdRoute.id) {
        setSelectedBusRouteId(String(createdRoute.id));
      }
      
      // Reset form
      setNewBusRoute({ routeCode: "", routeName: "", fromStop: "", toStop: "", estimatedDuration: "" });
      
      setSuccess("Bus route created successfully");
      setTimeout(() => setSuccess(null), 3000);
    } catch (err: any) {
      setError(err.response?.data?.message || "Failed to create bus route");
    } finally {
      setLoading(false);
    }
  };

  const createBus = (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedBusRouteId) {
      setError("Please select a bus route before adding a bus");
      return;
    }
    handleAction(
      () => adminAPI.createBus(Number(selectedBusRouteId), { ...newBus, routeId: Number(selectedBusRouteId) }),
      "Bus created successfully"
    );
  };

  const updateRoomStatus = (id: number, status: string) => {
    handleAction(() => adminAPI.updateRoomStatus(id, status), "Room status updated");
  };

  useEffect(() => {
    const loadRouteBuses = async () => {
      if (activeTab !== "bus-network" || !selectedBusRouteId) {
        setRouteBuses([]);
        return;
      }

      try {
        const res = await adminAPI.getBusesForRoute(Number(selectedBusRouteId));
        setRouteBuses(res.data.data || []);
      } catch {
        setRouteBuses([]);
      }
    };

    loadRouteBuses();
  }, [activeTab, selectedBusRouteId]);

  const fetchReport = async (type: string) => {
    setLoading(true);
    try {
      let res;
      if (type === "occupancy") res = await adminAPI.getOccupancyReport();
      else if (type === "fees") res = await adminAPI.getFeeReport(feePeriod);
      else if (type === "complaints") res = await adminAPI.getComplaintReport();
      else res = await adminAPI.getMaintenanceReport();
      setReportsData({ type, data: normalizeReportData(type, res.data.data) });
    } catch (err: any) {
      setError("Failed to fetch report");
    } finally {
      setLoading(false);
    }
  };

  const createUser = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError(null);
    try {
      if (!newUser.role) {
        throw new Error("Please select a role before creating the user");
      }

      const payload: any = {
        username: newUser.username,
        email: newUser.email,
        password: newUser.password,
        role: newUser.role,
        fullName: newUser.fullName,
      };

      if (newUser.role === "STUDENT") {
        payload.usn = newUser.usn;
        payload.department = newUser.department;
        payload.semester = Number(newUser.semester) || 1;
        payload.phoneNumber = newUser.phoneNumber;
        payload.parentPhoneNumber = newUser.parentPhoneNumber;
      } else {
        payload.employeeId = newUser.employeeId;
        payload.phoneNumber = newUser.phoneNumber;
        if (newUser.role === "WARDEN") payload.assignedBlock = newUser.assignedBlock;
        if (newUser.role === "MAINTENANCE_STAFF") payload.specialization = newUser.specialization;
      }

      const response = await adminAPI.createUser(payload);
      const createdUser = response.data?.data;
      setSuccess("User created successfully");
      setCreatedCredentials({
        username: createdUser?.username ?? newUser.username,
        password: newUser.password,
        role: createdUser?.role ?? newUser.role,
      });
      setNewUser({
        username: "",
        email: "",
        password: "",
        role: "",
        fullName: "",
        usn: "",
        department: "",
        semester: 1,
        phoneNumber: "",
        parentPhoneNumber: "",
        employeeId: "",
        assignedBlock: "",
        specialization: "",
      });
      setTimeout(() => setSuccess(null), 3000);
    } catch (err: any) {
      setError(err.response?.data?.message || err.response?.data?.error || err.message || "Failed to create user");
    } finally {
      setLoading(false);
    }
  };

  const filteredRooms = rooms.filter(r => 
    (!roomFilterBlock || r.block.toUpperCase() === roomFilterBlock.toUpperCase()) && 
    (!roomFilterStatus || r.status === roomFilterStatus)
  );

  return (
    <div className="dashboard-shell bg-slate-50">
      <div className="max-w-7xl mx-auto">
        <h1 className="text-2xl font-bold mb-6 text-slate-900">Admin Command Center</h1>
        
        <div className="dashboard-tabstrip">
          {["Applications", "Bus Passes", "Bus Network", "Rooms", "Complaints", "Payments", "Tasks", "Users", "Reports"].map(t => (
            <Button
              key={t}
              onClick={() => { setActiveTab(t.toLowerCase().replace(" ", "-")); setReportsData(null); }}
              variant={activeTab === t.toLowerCase().replace(" ", "-") ? "default" : "ghost"}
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

        <div className="dashboard-frame min-h-[400px] relative">
          {loading && (
            <div className="absolute inset-0 flex flex-col items-center justify-center gap-3 bg-white/60 rounded-xl z-10">
              <Spinner />
              <span className="text-slate-500 text-sm font-medium">Updating dashboard...</span>
            </div>
          )}
          
          {activeTab === "applications" && (
            <div className="overflow-x-auto">
              <table className="w-full text-sm text-left">
                <thead className="bg-gray-50 border-b">
                  <tr>
                    <th className="px-6 py-3">Student</th>
                    <th className="px-6 py-3">Status</th>
                    <th className="px-6 py-3">Block Preference</th>
                    <th className="px-6 py-3">Dues</th>
                  </tr>
                </thead>
                <tbody className="divide-y">
                  {applications.map(app => (
                    <tr key={app.id}>
                      <td className="px-6 py-4">{app.studentName}</td>
                      <td className="px-6 py-4"><StatusBadge status={app.status}/></td>
                      <td className="px-6 py-4 text-sm text-gray-600">{app.preferredBlock || 'Any'}</td>
                      <td className="px-6 py-4 text-sm text-gray-600">Dues: {formatCurrency(app.dues || 0)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
              <div className="p-4 bg-blue-50 text-sm text-blue-700 rounded-b">
                <strong>ℹ️ Note:</strong> Application approval is handled by Warden role. Admin can view applications here.
              </div>
            </div>
          )}

          {activeTab === "bus-passes" && (
            <div className="overflow-x-auto">
              <table className="w-full text-sm text-left">
                <thead className="bg-gray-50 border-b">
                  <tr>
                    <th className="px-6 py-3">Details</th>
                    <th className="px-6 py-3">Status</th>
                    <th className="px-6 py-3">Outcome</th>
                    <th className="px-6 py-3 text-right">Actions</th>
                  </tr>
                </thead>
                <tbody className="divide-y">
                  {busPasses.map(bp => (
                    <tr key={bp.id}>
                      <td className="px-6 py-4">
                        <div className="font-medium">{bp.studentName}</div>
                        <div className="text-xs text-gray-500">{bp.busNumber ? `Bus: ${bp.busNumber}` : ''}</div>
                        <div className="text-xs text-gray-500">Route: {bp.routeNumber}{bp.routeName ? ` | ${bp.routeName}` : ''}</div>
                      </td>
                      <td className="px-6 py-4"><StatusBadge status={bp.status}/></td>
                      <td className="px-6 py-4 text-xs font-mono">
                        {bp.status === "APPROVED" ? `PN: ${bp.passNumber || "Pending"} | By: ${bp.approvedByName || "Admin"}` : "-"}
                      </td>
                      <td className="px-6 py-4 text-right">
                        {bp.status === "PENDING" && (
                          <div className="space-x-2">
                            <Button onClick={()=>reviewBusPass(bp.id, "APPROVED")} size="sm" className="bg-green-600 hover:bg-green-700">Approve</Button>
                            <Button onClick={()=>reviewBusPass(bp.id, "REJECTED")} size="sm" variant="destructive">Reject</Button>
                          </div>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

          {activeTab === "bus-network" && (
            <div className="p-6 space-y-6">
              <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 bg-gray-50 p-4 rounded-xl border">
                <form onSubmit={createBusRoute} className="space-y-4">
                  <h3 className="font-bold border-b pb-2">New Bus Route</h3>
                  <Input className="h-10" placeholder="Route Code (e.g. BMTC-400E)" value={newBusRoute.routeCode} onChange={e => setNewBusRoute({ ...newBusRoute, routeCode: e.target.value })} required />
                  <Input className="h-10" placeholder="Route Name" value={newBusRoute.routeName} onChange={e => setNewBusRoute({ ...newBusRoute, routeName: e.target.value })} required />
                  <Input className="h-10" placeholder="From Stop" value={newBusRoute.fromStop} onChange={e => setNewBusRoute({ ...newBusRoute, fromStop: e.target.value })} required />
                  <Input className="h-10" placeholder="To Stop" value={newBusRoute.toStop} onChange={e => setNewBusRoute({ ...newBusRoute, toStop: e.target.value })} required />
                  <Input className="h-10" placeholder="Estimated Duration" value={newBusRoute.estimatedDuration} onChange={e => setNewBusRoute({ ...newBusRoute, estimatedDuration: e.target.value })} />
                  <Button className="w-full" type="submit">Add Route</Button>
                </form>

                <form onSubmit={createBus} className="space-y-4">
                  <h3 className="font-bold border-b pb-2">Add Bus to Route</h3>
                  <FormSelect
                    value={selectedBusRouteId || '__NONE__'}
                    onValueChange={value => setSelectedBusRouteId(value === '__NONE__' ? '' : value)}
                    options={[
                      { value: '__NONE__', label: 'Select Route' },
                      ...busRoutes.map((route: any) => ({ value: String(route.id), label: `${route.routeCode} | ${route.routeName}` })),
                    ]}
                  />
                  <Input className="h-10" placeholder="Bus Number" value={newBus.busNumber} onChange={e => setNewBus({ ...newBus, busNumber: e.target.value })} required />
                  <div>
                    <label className="text-sm font-medium text-gray-700 mb-1 block">Available Seats</label>
                    <Input className="h-10" type="number" min={1} placeholder="Capacity" value={newBus.capacity} onChange={e => setNewBus({ ...newBus, capacity: Number(e.target.value) })} required />
                  </div>
                  <Button className="w-full" type="submit">Add Bus</Button>
                </form>
              </div>

              <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
                <div className="dashboard-card">
                  <div className="flex items-center justify-between mb-4">
                    <h3 className="font-bold">Routes</h3>
                    <span className="text-xs text-gray-500">{busRoutes.length} routes</span>
                  </div>
                  <div className="space-y-3 max-h-[380px] overflow-auto pr-1">
                    {busRoutes.map((route: any) => (
                      <button
                        key={route.id}
                        type="button"
                        onClick={() => setSelectedBusRouteId(String(route.id))}
                        className={`w-full text-left rounded-lg border p-3 transition ${selectedBusRouteId === String(route.id) ? 'border-blue-400 bg-blue-50' : 'border-slate-200 bg-white'}`}
                      >
                        <div className="flex justify-between items-start gap-3">
                          <div>
                            <p className="font-medium">{route.routeCode}</p>
                            <p className="text-sm text-gray-600">{route.routeName}</p>
                            <p className="text-xs text-gray-500">{route.fromStop} → {route.toStop}</p>
                          </div>
                          <div className="text-right text-xs text-gray-500">
                            <div>{route.availableBuses} buses available</div>
                            <div>{route.totalBuses} total buses</div>
                          </div>
                        </div>
                      </button>
                    ))}
                  </div>
                </div>

                <div className="dashboard-card">
                  <div className="flex items-center justify-between mb-4">
                    <h3 className="font-bold">Available Buses</h3>
                    <span className="text-xs text-gray-500">{selectedBusRouteId ? routeBuses.length : 0} buses</span>
                  </div>
                  {!selectedBusRouteId ? (
                    <p className="text-sm text-gray-500">Select a route to view its buses.</p>
                  ) : routeBuses.length === 0 ? (
                    <p className="text-sm text-amber-700">No available buses on this route.</p>
                  ) : (
                    <div className="space-y-3 max-h-[380px] overflow-auto pr-1">
                      {routeBuses.map((bus: any) => (
                        <div key={bus.id} className="rounded-lg border p-3">
                          <div className="flex justify-between items-start gap-3">
                            <div>
                              <p className="font-medium">{bus.busNumber}</p>
                              <p className="text-xs text-gray-500">Capacity {bus.capacity} | Occupied {bus.occupiedSeats} | Free {bus.availableSeats}</p>
                            </div>
                            <StatusBadge status={bus.full ? 'FULL' : 'AVAILABLE'} />
                          </div>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              </div>
            </div>
          )}

          {activeTab === "rooms" && (
            <div className="p-6">
              <div className="grid grid-cols-1 gap-6 mb-8 bg-gray-50 p-4 rounded-xl border">
                 <form onSubmit={createRoom} className="space-y-4">
                    <h3 className="font-bold border-b pb-2">New Room</h3>
                    <div className="grid grid-cols-2 gap-2">
                      <Input className="h-10" placeholder="Room No" value={newRoom.roomNumber} onChange={e=>setNewRoom({...newRoom, roomNumber: e.target.value})} required/>
                      <Input className="h-10" placeholder="Block" value={newRoom.block} onChange={e=>setNewRoom({...newRoom, block: e.target.value})} required/>
                      <FormSelect
                        value={String(newRoom.floor)}
                        onValueChange={value => setNewRoom({...newRoom, floor: parseInt(value)})}
                        options={Array.from({ length: 11 }, (_, floor) => ({
                          value: String(floor),
                          label: `Floor ${floor}`,
                        }))}
                      />
                      <div className="h-10 rounded-md border border-slate-200 bg-slate-100 px-3 flex items-center text-sm text-slate-700">
                        Capacity: {newRoom.capacity} bed{newRoom.capacity > 1 ? 's' : ''}
                      </div>
                      <div className="col-span-2">
                       <FormSelect
                        value={newRoom.roomType}
                        onValueChange={value => setNewRoom({...newRoom, roomType: value, capacity: ROOM_TYPE_CAPACITY[value] ?? newRoom.capacity})}
                        options={[
                          { value: 'SINGLE', label: 'Single (1 bed)' },
                          { value: 'DOUBLE', label: 'Double (2 beds)' },
                          { value: 'TRIPLE', label: 'Triple (3 beds)' },
                        ]}
                       />
                      </div>
                      <p className="col-span-2 text-xs text-slate-500">
                        Capacity is auto-set from room type to avoid inconsistent room configuration.
                      </p>
                      <p className="col-span-2 text-xs text-slate-500">
                        Beds are auto-created as BED-1 to BED-{newRoom.capacity} when this room is added.
                      </p>
                    </div>
                    <Button className="w-full" type="submit">Add Room</Button>
                 </form>
              </div>

              <div className="flex gap-4 mb-4">
                  <Input className="w-48 text-sm" placeholder="Search Block..." value={roomFilterBlock} onChange={e=>setRoomFilterBlock(e.target.value)}/>
                  <div className="w-44">
                   <FormSelect
                    value={roomFilterStatus || '__ALL__'}
                    onValueChange={value => setRoomFilterStatus(value === '__ALL__' ? '' : value)}
                    options={[
                      { value: '__ALL__', label: 'Status: All' },
                      { value: 'AVAILABLE', label: 'Available' },
                      { value: 'FULL', label: 'Full' },
                    ]}
                   />
                  </div>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                {filteredRooms.map(r => (
                  <div key={r.id} className="dashboard-card">
                    <div className="flex justify-between items-center mb-2">
                       <span className="font-black text-lg">{r.block}-{r.roomNumber}</span>
                       <StatusBadge status={r.status}/>
                    </div>
                    <div className="text-xs text-gray-500 mb-4">{r.roomType} | Up to {r.capacity} beds</div>
                    <div className="flex flex-wrap gap-2 mb-4">
                      {r.beds?.map((b: any) => (
                        <div key={b.id} className={`text-[10px] px-2 py-1 rounded ${b.occupied ? "bg-red-50 text-red-700" : "bg-green-50 text-green-700"}`}>
                           {b.bedNumber}
                        </div>
                      ))}
                    </div>
                    <FormSelect
                      value={r.status}
                      onValueChange={value => updateRoomStatus(r.id, value)}
                      options={[
                        { value: 'AVAILABLE', label: 'Make Available' },
                        { value: 'UNDER_MAINTENANCE', label: 'Maintenance Mode' },
                      ]}
                      className="text-xs"
                    />
                  </div>
                ))}
              </div>
            </div>
          )}

          {activeTab === "complaints" && (
            <div className="p-6 space-y-4">
              {complaints.length === 0 ? (
                <p className="text-gray-500">No complaints found.</p>
              ) : (
                complaints.map((comp: any) => (
                  <div key={comp.id} className="dashboard-card">
                    <div className="flex justify-between items-start mb-3">
                      <div className="flex-1">
                        <p className="font-bold text-lg">{comp.title}</p>
                        <p className="text-sm text-gray-600 mt-1">Filed by: <span className="font-medium">{comp.studentName}</span> (ID: {comp.studentId})</p>
                      </div>
                      <StatusBadge status={comp.status} />
                    </div>
                    
                    <p className="text-sm text-gray-600 mb-3">{comp.description}</p>
                    
                    <div className="grid grid-cols-2 gap-2 text-sm text-gray-600 bg-gray-50 p-2 rounded">
                      <div>Category: <span className="font-medium">{comp.category}</span></div>
                      <div>Priority: <span className="font-medium">{comp.priority}</span></div>
                      <div>Location: <span className="font-medium">{comp.location}</span></div>
                      <div>Filed: <span className="font-medium">{formatDate(comp.createdAt)}</span></div>
                    </div>
                  </div>
                ))
              )}
            </div>
          )}

          {activeTab === "payments" && (
            <table className="w-full text-sm text-left">
              <thead className="bg-gray-50 border-b">
                <tr><th className="px-6 py-3">Student</th><th className="px-6 py-3">Amount</th><th className="px-6 py-3">Date</th><th className="px-6 py-3">Status</th></tr>
              </thead>
              <tbody className="divide-y">
                {payments.map(p => (
                  <tr key={p.id}>
                    <td className="px-6 py-4 font-medium">{p.studentName}</td>
                    <td className="px-6 py-4">{formatCurrency(p.amount)}</td>
                    <td className="px-6 py-4">{formatDate(p.paidAt || p.verifiedAt || p.createdAt)}</td>
                    <td className="px-6 py-4"><StatusBadge status={p.status}/></td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}

          {activeTab === "tasks" && (
             <table className="w-full text-sm text-left">
              <thead className="bg-gray-50 border-b">
                <tr><th className="px-6 py-3">Complaint</th><th className="px-6 py-3">Location</th><th className="px-6 py-3">Assignee</th><th className="px-6 py-3">Status</th></tr>
              </thead>
              <tbody className="divide-y">
                {tasks.map(t => (
                  <tr key={t.id}>
                    <td className="px-6 py-4 font-medium">{t.complaintTitle}</td>
                    <td className="px-6 py-4 text-sm text-gray-600">{t.location}</td>
                    <td className="px-6 py-4">{t.assignedToName}</td>
                    <td className="px-6 py-4"><StatusBadge status={t.status}/></td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}

          {activeTab === "users" && (
            <div className="p-6 grid grid-cols-1 lg:grid-cols-2 gap-6">
              <form onSubmit={createUser} className="dashboard-form">
                <h3 className="font-bold border-b pb-2">Create User (Admin Controlled)</h3>
                <Input placeholder="Full Name" value={newUser.fullName} onChange={e => setNewUser({ ...newUser, fullName: e.target.value })} required />
                <p className="text-sm font-medium text-slate-700">Username</p>
                <Input placeholder="Username" value={newUser.username} onChange={e => setNewUser({ ...newUser, username: e.target.value })} required />
                <Input type="email" placeholder="Email" value={newUser.email} onChange={e => setNewUser({ ...newUser, email: e.target.value })} required />
                <p className="text-sm font-medium text-slate-700">Password</p>
                <Input type="password" placeholder="Password" value={newUser.password} onChange={e => setNewUser({ ...newUser, password: e.target.value })} required />
                <FormSelect
                  value={newUser.role}
                  onValueChange={value => setNewUser({ ...newUser, role: value })}
                  placeholder="Select role"
                  options={[
                    { value: "STUDENT", label: "Student" },
                    { value: "WARDEN", label: "Warden" },
                    { value: "MAINTENANCE_STAFF", label: "Maintenance Staff" },
                    { value: "ADMIN", label: "Admin" },
                  ]}
                />

                {newUser.role === "STUDENT" && (
                  <>
                    <Input placeholder="USN" value={newUser.usn} onChange={e => setNewUser({ ...newUser, usn: e.target.value })} required />
                    <Input placeholder="Department" value={newUser.department} onChange={e => setNewUser({ ...newUser, department: e.target.value })} required />
                    <p className="text-sm font-medium text-slate-700">Semester</p>
                    <Input type="number" placeholder="Semester" value={newUser.semester} onChange={e => setNewUser({ ...newUser, semester: parseInt(e.target.value) || 1 })} required />
                    <p className="text-sm font-medium text-slate-700">Phone Number</p>
                    <Input placeholder="Phone Number" value={newUser.phoneNumber} onChange={e => setNewUser({ ...newUser, phoneNumber: e.target.value })} required />
                    <Input placeholder="Parent Phone Number" value={newUser.parentPhoneNumber} onChange={e => setNewUser({ ...newUser, parentPhoneNumber: e.target.value })} />
                  </>
                )}

                {newUser.role !== "STUDENT" && (
                  <>
                    <Input placeholder="Employee ID" value={newUser.employeeId} onChange={e => setNewUser({ ...newUser, employeeId: e.target.value })} required />
                    <p className="text-sm font-medium text-slate-700">Phone Number</p>
                    <Input placeholder="Phone Number" value={newUser.phoneNumber} onChange={e => setNewUser({ ...newUser, phoneNumber: e.target.value })} required />
                    {newUser.role === "WARDEN" && (
                      <Input placeholder="Assigned Block" value={newUser.assignedBlock} onChange={e => setNewUser({ ...newUser, assignedBlock: e.target.value })} required />
                    )}
                    {newUser.role === "MAINTENANCE_STAFF" && (
                      <Input placeholder="Specialization" value={newUser.specialization} onChange={e => setNewUser({ ...newUser, specialization: e.target.value })} required />
                    )}
                  </>
                )}

                <Button className="w-full" type="submit">Create User</Button>
              </form>

              <div className="dashboard-card p-6 space-y-4">
                <h3 className="font-bold border-b pb-2">Generated Credentials</h3>
                {createdCredentials ? (
                  <div className="space-y-2 text-sm">
                    <p><span className="font-semibold">Username:</span> {createdCredentials.username}</p>
                    <p><span className="font-semibold">Password:</span> {createdCredentials.password}</p>
                    <p><span className="font-semibold">Role:</span> {formatRoleLabel(createdCredentials.role)}</p>
                    <p className="text-xs text-slate-500">Share these credentials securely with the user.</p>
                  </div>
                ) : (
                  <div className="space-y-2 text-sm">
                    <p><span className="font-semibold">Username:</span> {newUser.username || "(not entered yet)"}</p>
                    <p><span className="font-semibold">Password:</span> {newUser.password || "(not entered yet)"}</p>
                    <p><span className="font-semibold">Role:</span> {formatRoleLabel(newUser.role)}</p>
                    <p className="text-xs text-slate-500">Preview of credentials currently being created.</p>
                  </div>
                )}
              </div>
            </div>
          )}

          {activeTab === "reports" && (
            <div className="p-8">
              <div className="flex flex-wrap gap-2 mb-8 bg-gray-50 p-4 rounded border">
                {["occupancy", "fees", "complaints", "maintenance"].map(r => (
                  <Button key={r} onClick={()=>fetchReport(r)} variant="secondary" className="uppercase">Get {r}</Button>
                ))}
                {reportsData?.type === "fees" && (
                  <div className="w-40">
                    <FormSelect
                      value={feePeriod}
                      onValueChange={value => setFeePeriod(value)}
                      options={[
                        { value: 'MONTHLY', label: 'Monthly' },
                        { value: 'YEARLY', label: 'Yearly' },
                        { value: 'ALL', label: 'Total' },
                      ]}
                    />
                  </div>
                )}
              </div>

              {reportsData && (
                <div className="grid grid-cols-1 md:grid-cols-3 gap-6 animate-in zoom-in-95">
                  {reportsData.type === "occupancy" && (
                    <>
                      <Card label="Total Rooms" value={reportsData.data.totalRooms}/>
                      <Card label="Occupied Beds" value={reportsData.data.occupiedBeds}/>
                      <Card label="Efficiency" value={`${((reportsData.data.occupiedBeds/(reportsData.data.totalCapacity||1))*100).toFixed(1)}%`}/>
                    </>
                  )}
                  {reportsData.type === "fees" && (
                    <>
                      <Card label="Collected" value={formatCurrency(reportsData.data.totalCollected)} color="text-green-600"/>
                      <Card label="Dues" value={formatCurrency(reportsData.data.totalPending)} color="text-red-600"/>
                      <Card label="Success Rate" value={`${(reportsData.data.collectionEfficiency || 0).toFixed(1)}%`}/>
                    </>
                  )}
                  {reportsData.type === "complaints" && (
                    <>
                      <Card label="Total Logged" value={reportsData.data.totalCount || 0}/>
                      <Card label="Resolved" value={reportsData.data.resolvedCount || 0}/>
                      <Card label="Turnaround" value={`${reportsData.data.avgResolutionTimeDays || 0} Days`}/>
                    </>
                  )}
                  {reportsData.type === "maintenance" && (
                    <>
                      <Card label="Active" value={reportsData.data.activeTasks}/>
                      <Card label="Resolved" value={reportsData.data.completedTasks}/>
                      <Card label="Labor Power" value={`${(reportsData.data.staffUtilization || 0).toFixed(0)}%`}/>
                    </>
                  )}
                </div>
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

const Card = ({ label, value, color="" }: { label: string, value: any, color?: string }) => (
  <div className="dashboard-card p-6">
    <div className="text-gray-500 text-xs font-bold uppercase mb-2">{label}</div>
    <div className={`text-3xl font-black ${color}`}>{value}</div>
  </div>
);

export default AdminDashboard;
