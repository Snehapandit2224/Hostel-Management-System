# HMS - Hostel Management System - FINAL SETUP & TESTING GUIDE

## Project Structure

```
Project_Code/
├── hms-refined/          # Backend (Spring Boot)
├── hms-frontend/         # Frontend (React + TypeScript)
└── test-api.sh          # API Test Script
```

## Prerequisites

- Java 17+
- Maven 3.8+
- Node.js 16+
- npm

## Setup Instructions

### 1. Backend Setup

```bash
cd hms-refined

# Clean and rebuild
mvn clean install

# Start the server
mvn spring-boot:run
```

**Backend runs on**: `http://localhost:8080`

### 2. Frontend Setup

In a **new terminal**:

```bash
cd hms-frontend

# Install dependencies
npm install

# Start development server
npm run dev
```

**Frontend runs on**: `http://localhost:3000`

## Demo Credentials

### Student Account
- **Username**: `student1`
- **Password**: `student123`

### Warden Account
- **Username**: `warden1`
- **Password**: `warden123`

### Admin Account
- **Username**: `admin`
- **Password**: `admin123`

### Maintenance Staff
- **Username**: `staff1` or `staff2`
- **Password**: `staff123`

---

## API Testing

### Option 1: Using Web Frontend

Simply navigate to `http://localhost:3000` and login with any demo credentials above.

### Option 2: Using cURL (Command Line)

#### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"student1","password":"student123"}'
```

**Response** (example):
```json
{
  "success": true,
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJzdHVkZW50MSIsInJvbGUiOiJTVFVERU5UIiwiaWF0IjoxNzEwNzkyNjQwLCJleHAiOjE3MTA4Nzg0NDB9.xxx",
    "tokenType": "Bearer",
    "username": "student1",
    "role": "STUDENT",
    "userId": 5
  }
}
```

#### Use Token for Authenticated Requests

```bash
TOKEN="eyJhbGc..."  # From login response

# Get Current User
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/auth/me

# Get Hostel Applications
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/student/applications

# Get Complaints
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/student/complaints

# Get Fee Payments
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/student/fees

# Get Bus Pass
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/student/bus-pass
```

---

## Available API Endpoints

### Authentication (`/api/auth`)
- `POST /auth/login` - Login user (returns JWT token)
- `POST /auth/register` - Register new user
- `GET /auth/me` - Get current user info (requires JWT)

### Student (`/api/student`)
- `GET /student/profile` - Get student profile
- `GET /student/applications` - List hostel applications
- `POST /student/applications` - Create new application
- `GET /student/complaints` - List complaints
- `POST /student/complaints` - Create new complaint
- `GET /student/fees` - List fee payments
- `GET /student/bus-pass` - Get bus pass info
- `POST /student/bus-pass` - Apply for bus pass

### Admin (`/api/admin`)
- `GET /admin/applications` - List all applications
- `PUT /admin/applications/{id}/approve` - Approve application
- `PUT /admin/applications/{id}/reject` - Reject application
- `GET /admin/reports` - Get reports
- `POST /admin/reports` - Generate report

### Warden (`/api/warden`)
- `GET /warden/complaints` - List complaints for validation
- `PUT /warden/complaints/{id}/validate` - Validate complaint
- `GET /warden/maintenance-tasks` - List maintenance tasks
- `POST /warden/maintenance-tasks` - Create maintenance task

### Maintenance (`/api/maintenance`)
- Task endpoints for maintenance staff

---

## Database Access

**H2 Console** (in-memory database):
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:hmsdb`
- Username: `sa`
- Password: (leave empty)

---

## Troubleshooting

### Frontend Can't Connect to Backend

**Problem**: Network error or CORS issue

**Solution**: 
- Ensure backend is running on port 8080
- Check that CORS is enabled in SecurityConfig
- Verify frontend is on port 3000

### Login Fails - Wrong Password

**Solution**: Use the correct credentials listed above

### JWT Token Error

**Problem**: "JWT strings must contain exactly 2 period characters"

**Solution**:
- Clear browser localStorage: Press F12 → Application → Storage → Local Storage → Clear
- Re-login
- Check browser console for detailed errors

### Port Already in Use

**Backend (port 8080)**:
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Mac/Linux
lsof -i :8080
kill -9 <PID>
```

**Frontend (port 3000)**:
```bash
# Windows
netstat -ano | findstr :3000
taskkill /PID <PID> /F

# Mac/Linux
lsof -i :3000
kill -9 <PID>
```

---

## Testing Workflow

### 1. Student Journey
- Login as `student1`
- View hostel applications
- Create new application (preferred block: A, room type: DOUBLE)
- View complaints
- Create new complaint (category: PLUMBING)
- View fees

### 2. Admin Journey
- Login as `admin`
- View all applications
- Approve/Reject applications

### 3. Warden Journey
- Login as `warden1`
- View complaints for validation
- View maintenance tasks

---

## Architecture Overview

### Backend (Spring Boot)
- **Framework**: Spring Boot 3.2.4
- **Database**: H2 (in-memory) or MySQL
- **Security**: JWT + Spring Security
- **Patterns Used**:
  - Factory Pattern (Payment Processing)
  - Observer Pattern (Notifications)
  - Adapter Pattern (Razorpay Integration)
  - Singleton Pattern (AppConfig, JwtUtil)

### Frontend (React)
- **Framework**: React 18 + TypeScript
- **Styling**: Tailwind CSS
- **State Management**: Zustand
- **HTTP Client**: Axios
- **Routing**: React Router v6

### Key Features
- ✅ Role-based authentication (Student, Warden, Admin, Maintenance)
- ✅ JWT token-based security
- ✅ CORS enabled for cross-origin requests
- ✅ Protected routes on frontend
- ✅ Complete CRUD operations for applications, complaints, fees
- ✅ Admin approval workflow
- ✅ Warden complaint validation
- ✅ Maintenance task management

---

## File Structure

### Backend
```
hms-refined/
├── src/main/java/com/hms/
│   ├── HostelManagementSystemApplication.java
│   ├── entity/              (14 JPA entities)
│   ├── repository/          (14 repositories)
│   ├── service/             (9 services)
│   ├── controller/          (5 controllers)
│   ├── dto/
│   │   ├── request/         (13 DTOs)
│   │   └── response/        (11 DTOs)
│   ├── config/              (Security, JWT, DataSeeder)
│   ├── exception/           (GlobalExceptionHandler, 6 custom exceptions)
│   ├── factory/             (Payment processors)
│   ├── adapter/             (Razorpay adapter)
│   └── observer/            (Event publishing)
└── pom.xml
```

### Frontend
```
hms-frontend/
├── src/
│   ├── api/
│   │   └── client.ts        (API endpoints)
│   ├── store/
│   │   └── authStore.ts     (Zustand auth store)
│   ├── pages/
│   │   ├── LoginPage.tsx
│   │   ├── StudentDashboard.tsx
│   │   ├── AdminDashboard.tsx
│   │   └── WardenDashboard.tsx
│   ├── components/
│   │   ├── Layout.tsx
│   │   └── ProtectedRoute.tsx
│   ├── App.tsx
│   └── main.tsx
└── package.json
```

---

## Next Steps

1. ✅ Start backend: `mvn spring-boot:run`
2. ✅ Start frontend: `npm run dev`
3. ✅ Open `http://localhost:3000`
4. ✅ Login with demo credentials
5. ✅ Test all features

---

## Support

For issues or questions:
1. Check browser console (F12) for detailed errors
2. Check server logs in terminal
3. Clear localStorage and refresh
4. Restart both servers

---

**Happy Testing! 🚀**
