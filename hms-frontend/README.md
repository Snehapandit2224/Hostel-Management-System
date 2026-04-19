# HMS Frontend

A React + TypeScript frontend for the Hostel Management System.

## Features

- **Authentication**: Login system with role-based access (Student, Warden, Admin)
- **Student Dashboard**: View applications, complaints, and fees
- **Admin Dashboard**: Approve/reject hostel applications
- **Warden Dashboard**: Manage complaints and maintenance tasks
- **API Integration**: Connected to Spring Boot backend on port 8080

## Setup

### Prerequisites
- Node.js 16+ and npm

### Installation

```bash
# Install dependencies
npm install

# Start development server
npm run dev

# Build for production
npm run build

# Preview production build
npm run preview
```

The frontend will be available at `http://localhost:3000`

## Project Structure

```
src/
├── api/           # API client and endpoints
├── store/         # Zustand state management (auth)
├── pages/         # Page components (Login, Dashboards)
├── components/    # Reusable components (Layout, ProtectedRoute)
├── App.tsx        # Main app with routing
└── main.tsx       # Entry point
```

## Demo Credentials

- **Student**: student1 / password123
- **Warden**: warden1 / password123  
- **Admin**: admin1 / password123

## Tech Stack

- React 18
- TypeScript
- React Router v6
- Tailwind CSS
- Zustand (state management)
- Axios (HTTP client)
- Vite (build tool)
