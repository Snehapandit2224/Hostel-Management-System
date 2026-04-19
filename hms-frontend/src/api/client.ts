import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add token to requests
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token && token.length > 0) {
    config.headers.Authorization = `Bearer ${token}`;
    console.log('[API] Request with token:', config.url, 'Token length:', token.length);
  } else if (token === null) {
    console.log('[API] No token in localStorage');
  } else {
    console.warn('[API] Token is empty string in localStorage');
  }
  return config;
}, (error) => {
  console.error('[API] Request interceptor error:', error);
  return Promise.reject(error);
});

// Handle responses
api.interceptors.response.use(
  (response) => {
    console.log('[API] Response from', response.config.url, response.status);
    return response;
  },
  (error) => {
    if (error.response?.status === 401) {
      console.warn('[API] Unauthorized - clearing token');
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.location.href = '/login';
    }
    console.error('[API] Error:', error.message, error.response?.data);
    return Promise.reject(error);
  }
);

// Auth endpoints
export const authAPI = {
  login: (username: string, password: string) => {
    console.log('[API] Logging in:', username);
    return api.post('/auth/login', { username, password });
  },
  getCurrentUser: (token?: string) =>
    api.get('/auth/me', token
      ? { headers: { Authorization: `Bearer ${token}` } }
      : undefined),
  register: (data: any) =>
    api.post('/auth/register', data),
};

// Student endpoints
// BUG FIX: All URLs corrected to match backend StudentController mappings:
//   /student/profile        → does NOT exist on backend (removed)
//   /student/applications   ✅ exists
//   /student/complaints     ✅ exists
//   /student/payments       ✅ exists (was /student/fees — already fixed)
//   /student/bus-pass/apply ✅ exists (POST)
//   /student/bus-pass       ✅ exists (GET)
export const studentAPI = {
  getApplications: () => api.get('/student/applications'),
  getAvailableRooms: () => api.get('/student/rooms/available'),
  getBusRoutes: () => api.get('/student/bus/routes'),
  getBusesForRoute: (routeId: number) => api.get(`/student/bus/routes/${routeId}/buses`),
  createApplication: (data: any) => api.post('/student/applications', data),
  getComplaints: () => api.get('/student/complaints'),
  createComplaint: (data: any) => api.post('/student/complaints', data),
  getFeePayments: () => api.get('/student/payments'),
  initiatePayment: (data: any) => api.post('/student/payments/initiate', data),
  getBusPass: () => api.get('/student/bus-pass'),
  applyForBusPass: (data: any) => api.post('/student/bus-pass/apply', data),
  cancelBusPass: (id: number) => api.delete(`/student/bus-pass/${id}/cancel`),
  getNotifications: () => api.get('/student/notifications'),
  markNotificationRead: (id: number) => api.put(`/student/notifications/${id}/read`),
  markAllNotificationsRead: () => api.put('/student/notifications/read-all'),
};

// Admin endpoints
// BUG FIX: /admin/applications/{id}/approve and /reject do NOT exist on backend.
//   Backend uses PUT /admin/applications (no sub-action routes).
//   Correct warden-level review endpoint: PUT /warden/applications/{id}/review
//   Admin reports endpoint: /admin/reports/occupancy, /admin/reports/fees, etc. (not /admin/reports)
export const adminAPI = {
  getApplications: () => api.get('/admin/applications'),
  reviewApplication: (id: number, decision: string, reason?: string) =>
    api.put(`/warden/applications/${id}/review`, {
      decision,
      ...(reason ? { rejectionReason: reason } : {}),
    }),
  getAllComplaints: () => api.get('/admin/complaints'),
  getAllPayments: () => api.get('/admin/payments'),
  getAllTasks: () => api.get('/admin/tasks'),
  getAllBusPasses: () => api.get('/admin/bus-pass'),
  reviewBusPass: (id: number, decision: string, remarks?: string) =>
    api.put(`/admin/bus-pass/${id}/review`, { decision, remarks }),
  createUser: (data: any) => api.post('/admin/users', data),
  getRooms: () => api.get('/admin/rooms'),
  getRoomById: (id: number) => api.get(`/admin/rooms/${id}`),
  createRoom: (data: any) => api.post('/admin/rooms', data),
  updateRoomStatus: (id: number, status: string) =>
    api.put(`/admin/rooms/${id}/status`, null, { params: { status } }),
  addBed: (roomId: number, data: any) => api.post(`/admin/rooms/${roomId}/beds`, data),
  getBusRoutes: () => api.get('/admin/bus/routes'),
  createBusRoute: (data: any) => api.post('/admin/bus/routes', data),
  getBusesForRoute: (routeId: number) => api.get(`/admin/bus/routes/${routeId}/buses`),
  createBus: (routeId: number, data: any) => api.post(`/admin/bus/routes/${routeId}/buses`, data),
  getOccupancyReport: () => api.get('/admin/reports/occupancy'),
  getFeeReport: (period = 'ALL') => api.get(`/admin/reports/fees?period=${period}`),
  getComplaintReport: () => api.get('/admin/reports/complaints'),
  getMaintenanceReport: () => api.get('/admin/reports/maintenance'),
};

// Warden endpoints
// BUG FIX: /warden/maintenance-tasks does NOT exist on backend.
//   Correct endpoint: GET /maintenance/tasks (MaintenanceController)
//   BUG FIX: /warden/complaints/{id}/validate body must be { decision, priority?, rejectionReason? }
//   not { remarks } — backend ValidateComplaintRequestDTO uses decision/priority/rejectionReason
export const wardenAPI = {
  getComplaints: () => api.get('/warden/complaints'),
  validateComplaint: (id: number, decision: string, priority?: string, rejectionReason?: string) =>
    api.put(`/warden/complaints/${id}/validate`, { decision, priority, rejectionReason }),
  assignComplaint: (id: number, staffId: number) =>
    api.post(`/warden/complaints/${id}/assign`, { staffId }),
  getStaff: () => api.get('/warden/staff'),
  getApplications: () => api.get('/warden/applications'),
  reviewApplication: (id: number, decision: string, remarks?: string, rejectionReason?: string) =>
    api.put(`/warden/applications/${id}/review`, { decision, remarks, rejectionReason }),
  allocateRoom: (applicationId: number, roomId: number | null, bedId: number) =>
    api.post(`/warden/applications/${applicationId}/allocate`, null, {
      params: roomId ? { roomId, bedId } : { bedId },
    }),
  allocateBed: (applicationId: number, bedId: number) =>
    api.post(`/warden/applications/${applicationId}/allocate`, null, {
      params: { bedId },
    }),
  getAllPayments: () => api.get('/warden/payments'),
  verifyPayment: (id: number) => api.put(`/warden/payments/${id}/verify`),
  getRooms: () => api.get('/warden/rooms'),
  getAvailableRooms: () => api.get('/warden/rooms/available'),
  updateRoomStatus: (id: number, status: string) =>
    api.put(`/warden/rooms/${id}/status`, null, { params: { status } }),
  getOccupants: (roomId: number) => api.get(`/warden/rooms/${roomId}/occupants`),
  evictOccupant: (roomId: number, data: any) =>
    api.post(`/warden/rooms/${roomId}/evict-occupant`, data),
  getMaintenanceTasks: () => api.get('/maintenance/tasks'),
  getNotifications: () => api.get('/warden/notifications'),
};

// Maintenance Staff endpoints
export const maintenanceAPI = {
  getMyTasks: () => api.get('/maintenance/tasks/my'),
  getAllTasks: () => api.get('/maintenance/tasks'),
  updateTaskStatus: (id: number, data: any) =>
    api.put(`/maintenance/tasks/${id}/status`, data),
  getNotifications: () => api.get('/maintenance/notifications'),
  markNotificationRead: (id: number) => api.put(`/maintenance/notifications/${id}/read`),
};

export default api;
