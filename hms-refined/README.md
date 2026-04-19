# Hostel Management System
### Spring Boot MVC Backend | Team J3 | PES University
**UE23CS352B – OOAD Mini-Project | AY 2025–26**

---

## Team Members
| USN | Name |
|-----|------|
| PES1UG23CS574 | Siansha Bhushan |
| PES1UG23CS583 | Sneha Pandit |
| PES1UG23CS592 | Sreejata Maity |
| PES1UG23CS594 | Sri Sucheta.P |

---

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+

### Run (H2 in-memory — no DB setup needed)
```bash
cd hostel-management-system
mvn spring-boot:run
```
Server starts at: `http://localhost:8080`
H2 Console: `http://localhost:8080/h2-console`

### Run with MySQL (production)
1. Create database: `CREATE DATABASE hmsdb;`
2. In `application.properties`, uncomment MySQL section and comment H2 section
3. Set your MySQL `username` and `password`
4. Change `ddl-auto=create-drop` to `ddl-auto=update`
5. `mvn spring-boot:run`

---

## Project Structure (101 Java files, ~5000 lines)

```
src/main/java/com/hms/
│
├── HostelManagementSystemApplication.java   ← Entry point
│
├── entity/           ← 14 JPA entities (User hierarchy + domain objects)
├── repository/       ← 14 Spring Data JPA interfaces
│
├── observer/         ← Observer Pattern (Behavioral)
│   ├── HmsEventObserver.java     ← Observer interface
│   ├── EventPublisher.java       ← Subject (manages observers)
│   ├── HmsEvent.java             ← 30+ event types
│   ├── EventPayload.java         ← Event data carrier
│   └── NotificationObserver.java ← Concrete observer (persists notifications)
│
├── factory/          ← Factory Method Pattern (Creational)
│   ├── PaymentProcessor.java           ← Product interface
│   ├── CardPaymentProcessor.java       ← Concrete product
│   ├── UpiPaymentProcessor.java        ← Concrete product
│   ├── NetBankingPaymentProcessor.java ← Concrete product (OCP demo)
│   └── PaymentProcessorFactory.java    ← The Factory
│
├── adapter/          ← Adapter Pattern (Structural)
│   ├── ExternalRazorpayGateway.java    ← Adaptee (incompatible 3rd-party)
│   └── RazorpayPaymentAdapter.java     ← Adapter (bridges to PaymentProcessor)
│
├── config/           ← Singleton Pattern (Creational)
│   ├── AppConfig.java      ← Singleton config (JWT secret, expiry)
│   ├── JwtUtil.java        ← JWT generation + validation
│   ├── SecurityConfig.java ← Spring Security + RBAC
│   └── DataSeeder.java     ← Demo data on startup
│
├── security/
│   ├── JwtAuthFilter.java        ← JWT filter (once per request)
│   └── UserDetailsServiceImpl.java
│
├── exception/
│   ├── GlobalExceptionHandler.java  ← Centralised error responses
│   └── [6 custom exception classes]
│
├── dto/
│   ├── request/   ← 13 request DTOs (validated with @Valid)
│   └── response/  ← 11 response DTOs (ApiResponse<T> wrapper)
│
├── service/         ← 9 service interfaces (DIP)
│   └── impl/        ← 9 service implementations (SRP)
│
└── controller/      ← 5 GRASP Controllers
    ├── AuthController.java          ← /api/auth
    ├── StudentController.java       ← /api/student
    ├── WardenController.java        ← /api/warden
    ├── MaintenanceController.java   ← /api/maintenance
    └── AdminController.java         ← /api/admin
```

---

## Mandatory UML Fixes Applied

| Fix Required | Implementation |
|---|---|
| Add room allocation | `ApplicationService.allocateRoomAndBed()` — enforces capacity, status |
| Add bed allocation | `Bed` entity with `BedStatus`; assigned to `Student.allocatedBed` |
| Add bus pass feature | `BusPass` entity + `BusPassService` + student/admin endpoints |
| Remove offline steps | All 5 complaint steps are API-driven (no manual steps) |
| Warden in auth system | `Warden extends User` with `Role.WARDEN`; JWT protected |
| Warden not handle everything | Warden controller delegates to 6 separate services |
| GRASP Controller pattern | 5 explicit controller classes, one per actor |
| Payment extensible (OCP) | Factory pattern; add `case "WALLET"` without touching FeeService |

---

## Design Patterns

| Pattern | Category | File | Purpose |
|---------|----------|------|---------|
| Singleton | Creational | `AppConfig.java` | One config instance, shared globally |
| Factory Method | Creational | `PaymentProcessorFactory.java` | Create right payment processor at runtime |
| Adapter | Structural | `RazorpayPaymentAdapter.java` | Bridge incompatible Razorpay SDK |
| Observer | Behavioral | `EventPublisher` + `NotificationObserver` | Auto-notify on any state change |

---

## Role-Based Access Control

| Endpoint Prefix | Roles Allowed |
|---|---|
| `/api/auth/**` | Public |
| `/api/student/**` | STUDENT, ADMIN |
| `/api/warden/**` | WARDEN, ADMIN |
| `/api/maintenance/**` | MAINTENANCE_STAFF, WARDEN, ADMIN |
| `/api/admin/**` | ADMIN only |

---

## Demo Login Flow

```bash
# 1. Login as student
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"student1","password":"student123"}'
# → copy the token

# 2. Apply for hostel
curl -X POST http://localhost:8080/api/student/applications \
  -H "Authorization: Bearer TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"preferredBlock":"A","preferredRoomType":"TRIPLE"}'

# 3. Login as warden and approve
curl -X POST http://localhost:8080/api/auth/login \
  -d '{"username":"warden1","password":"warden123"}'

curl -X PUT http://localhost:8080/api/warden/applications/1/review \
  -H "Authorization: Bearer WARDEN_TOKEN" \
  -d '{"decision":"APPROVED","roomId":1,"bedId":1}'

# 4. Student checks notifications (Observer fired 2 events automatically)
curl http://localhost:8080/api/student/notifications \
  -H "Authorization: Bearer TOKEN"
```

---

## Technology Stack
- **Java 17** with Records + Pattern Matching
- **Spring Boot 3.2.4** — web, security, data-jpa, validation
- **Spring Security** — JWT stateless authentication, method-level RBAC
- **H2** (dev) / **MySQL** (prod) — switchable via properties
- **Hibernate/JPA** — JOINED inheritance strategy for User hierarchy
- **Lombok** — boilerplate reduction
- **jjwt 0.11.5** — JWT tokens
- **Jackson** — JSON serialization

