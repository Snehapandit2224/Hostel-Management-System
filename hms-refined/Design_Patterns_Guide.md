# Hostel Management System — Design Patterns & Principles Guide
## Team J3 | PES University | OOAD 2025–26

---

## Design Patterns Implemented

---

### 1. SINGLETON PATTERN (Creational)
**File:** `src/main/java/com/hms/config/AppConfig.java`

**Intent:** Ensure a class has only one instance and provide a global point of access to it.

**Implementation:**
```java
@Component   // Spring guarantees exactly ONE instance per application context
@Getter
public class AppConfig {
    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration-ms}")
    private long jwtExpirationMs;

    public AppConfig() {
        // This constructor runs ONCE in the JVM lifecycle
        System.out.println("[Singleton] AppConfig instantiated — only once per JVM run.");
    }
}
```

**Why it works:**
- Spring's `@Component` with default scope (`singleton`) creates exactly one instance
- Any bean that `@Autowired AppConfig` receives the same object reference
- `JwtUtil`, `SecurityConfig`, and `DataSeeder` all share the same `AppConfig`

**Proof:** Add `System.identityHashCode(appConfig)` in two different beans — same number.

---

### 2. FACTORY METHOD PATTERN (Creational)
**Files:** `factory/PaymentProcessor.java`, `factory/PaymentProcessorFactory.java`,
`factory/CardPaymentProcessor.java`, `factory/UpiPaymentProcessor.java`,
`factory/NetBankingPaymentProcessor.java`

**Intent:** Define an interface for creating objects, but let subclasses/a factory decide which class to instantiate.

**Product Interface:**
```java
public interface PaymentProcessor {
    String processPayment(BigDecimal amount, String metadata);
    boolean verifyTransaction(String transactionId);
    String getProcessorName();
}
```

**The Factory:**
```java
@Component
public class PaymentProcessorFactory {
    public PaymentProcessor getProcessor(String method) {
        return switch (method.toUpperCase()) {
            case "CARD"        -> new CardPaymentProcessor();
            case "UPI"         -> new UpiPaymentProcessor();
            case "NET_BANKING" -> new NetBankingPaymentProcessor();
            // Add "WALLET" -> new WalletPaymentProcessor() here — zero other changes
            default -> throw new InvalidPaymentMethodException("Unsupported: " + method);
        };
    }
}
```

**Consumer (FeeService) — only knows the interface:**
```java
PaymentProcessor processor = processorFactory.getProcessor(req.getPaymentMethod());
String txnId = processor.processPayment(req.getAmount(), req.getPaymentMetadata());
```

**OCP Proof:** `NetBankingPaymentProcessor` was added without touching `FeeServiceImpl` or
`CardPaymentProcessor`. One new class + one new `case` = complete extension.

---

### 3. ADAPTER PATTERN (Structural)
**Files:** `adapter/ExternalRazorpayGateway.java` (Adaptee),
`adapter/RazorpayPaymentAdapter.java` (Adapter)

**Intent:** Convert the interface of a class into another interface clients expect.
Adapter lets classes work together that couldn't otherwise because of incompatible interfaces.

**The Problem — Incompatible External API:**
```java
// External SDK (cannot modify this):
public class ExternalRazorpayGateway {
    // Takes amount in PAISE (not rupees), returns JSON string
    public String initiateCharge(int amountInPaise, String currency, String source) { ... }
    // Different method name, different semantics
    public boolean checkPaymentStatus(String razorpayPaymentId) { ... }
}
```

**The Adapter — bridges incompatibility:**
```java
public class RazorpayPaymentAdapter implements PaymentProcessor {  // Our interface
    private final ExternalRazorpayGateway razorpay;  // Wraps the Adaptee

    @Override
    public String processPayment(BigDecimal amount, String metadata) {
        // ADAPT: BigDecimal rupees → int paise
        int amountInPaise = amount.multiply(BigDecimal.valueOf(100)).intValue();
        // ADAPT: call different method name
        String rawResponse = razorpay.initiateCharge(amountInPaise, "INR", metadata);
        // ADAPT: parse JSON → extract plain string
        JsonNode node = objectMapper.readTree(rawResponse);
        return node.path("razorpay_payment_id").asText();
    }

    @Override
    public boolean verifyTransaction(String transactionId) {
        // ADAPT: our name → their name
        return razorpay.checkPaymentStatus(transactionId);
    }
}
```

**Result:** `FeeService` calls `processor.processPayment(...)` identically whether
the processor is Card, UPI, or Razorpay. Zero code change in FeeService.

---

### 4. OBSERVER PATTERN (Behavioral)
**Files:** `observer/HmsEventObserver.java` (Observer interface),
`observer/EventPublisher.java` (Subject),
`observer/HmsEvent.java` (Event enum),
`observer/EventPayload.java` (Data carrier),
`observer/NotificationObserver.java` (Concrete Observer)

**Intent:** Define a one-to-many dependency between objects so that when one object
changes state, all its dependents are notified automatically.

**Subject (EventPublisher):**
```java
@Component
public class EventPublisher {
    private final List<HmsEventObserver> observers = new ArrayList<>();

    public void register(HmsEventObserver observer) { observers.add(observer); }

    public void publish(HmsEvent event, EventPayload payload) {
        for (HmsEventObserver observer : observers) {
            observer.onEvent(event, payload);   // Notify all registered observers
        }
    }
}
```

**Observer (NotificationObserver) — self-registers at startup:**
```java
@Component
public class NotificationObserver implements HmsEventObserver {
    @PostConstruct
    public void init() {
        eventPublisher.register(this);  // Registers itself — zero config required
    }

    @Override
    public void onEvent(HmsEvent event, Object payload) {
        // Persists a Notification row for the recipient
        notificationRepository.save(buildNotification(event, (EventPayload) payload));
    }
}
```

**Producers fire events (ComplaintServiceImpl example):**
```java
// Student raises complaint → event fires → observer saves notification automatically
complaintRepo.save(complaint);
eventPublisher.publish(HmsEvent.COMPLAINT_RAISED, EventPayload.builder()
    .entityId(complaint.getId())
    .recipientId(student.getId())
    .message("Your complaint #" + complaint.getId() + " has been submitted.")
    .referenceType("COMPLAINT")
    .build());
```

**All events fired across the system:**
| Producer Service     | Events Published                                          |
|----------------------|-----------------------------------------------------------|
| ApplicationService   | SUBMITTED, APPROVED, REJECTED, WAITLISTED, BED_ALLOCATED  |
| FeeService           | PAYMENT_INITIATED, PAYMENT_SUCCESS, PAYMENT_FAILED, VERIFIED |
| ComplaintService     | COMPLAINT_RAISED, VALIDATED, REJECTED, ASSIGNED           |
| MaintenanceTaskService | TASK_CREATED through TASK_COMPLETED (7 transitions)    |
| BusPassService       | BUS_PASS_APPLIED, APPROVED, REJECTED                      |

**Extensibility (OCP):** Add a new observer (e.g. `EmailNotificationObserver`,
`SmsObserver`) without touching any producer service:
```java
@Component
public class EmailNotificationObserver implements HmsEventObserver {
    @PostConstruct
    public void init() { eventPublisher.register(this); }

    @Override
    public void onEvent(HmsEvent event, Object payload) {
        // Send email via SMTP — zero changes to ComplaintService/FeeService/etc.
    }
}
```

---

## SOLID Principles Applied

### SRP — Single Responsibility Principle
Every class has exactly one reason to change:

| Class | Single Responsibility |
|-------|-----------------------|
| `AppConfig` | Holds config values only |
| `JwtUtil` | JWT generation/validation only |
| `PaymentProcessorFactory` | Creates PaymentProcessor instances only |
| `RazorpayPaymentAdapter` | Interface translation only |
| `ComplaintServiceImpl` | Complaint lifecycle only (not task mgmt) |
| `MaintenanceTaskServiceImpl` | Task lifecycle only (not complaint mgmt) |
| `NotificationObserver` | Persistence of notifications only |
| `GlobalExceptionHandler` | Exception → HTTP response mapping only |
| `DataSeeder` | Demo data seeding only |

### OCP — Open/Closed Principle
**Payment System:** Open for extension, closed for modification.
- Add `WalletPaymentProcessor` → zero changes to `FeeServiceImpl`
- Add `SmsNotificationObserver` → zero changes to any service
- Add new `HmsEvent` → only observer `onEvent` switch needs updating

### DIP — Dependency Inversion Principle
High-level modules depend on abstractions, not concretions:

```
FeeServiceImpl  →  PaymentProcessor (interface)  ←  CardPaymentProcessor
                                                  ←  UpiPaymentProcessor
                                                  ←  RazorpayPaymentAdapter

ComplaintServiceImpl  →  ComplaintRepository (interface)  ←  JPA impl (Spring)

AuthController  →  AuthService (interface)  ←  AuthServiceImpl
```

All `@Autowired` injections inject interfaces. Spring resolves concrete implementations.

### Low Coupling (GRASP)
**UML Fix:** Warden no longer directly handles everything.

Before (UML violation):
```
Warden → allocateRoom() + validateComplaint() + verifyFee() + generateReport()
```

After (fixed):
```
WardenController → ApplicationService.reviewApplication()
WardenController → ComplaintService.validateComplaint()
WardenController → FeeService.verifyPayment()
WardenController → ReportService.generateOccupancyReport()
```
Each service is independently testable. Warden only orchestrates via controller.

### High Cohesion (GRASP)
Each service package handles only closely related operations:
- `ApplicationServiceImpl`: submit → review → allocate (one flow)
- `ComplaintServiceImpl`: raise → validate → assign (one flow)
- `MaintenanceTaskServiceImpl`: lifecycle state machine only

### GRASP Controller Pattern
Five GRASP controllers mediate between actors and system operations:

| Controller | Actor | System Operations Mediated |
|------------|-------|---------------------------|
| `AuthController` | Any | register, login, getMe |
| `StudentController` | Student | 15 student use-cases |
| `WardenController` | Warden | review, allocate, validate, verify, reports |
| `MaintenanceController` | Staff | view tasks, update status |
| `AdminController` | Admin | room setup, bus pass, all views, all reports |

---

## Entity Relationship Summary

```
User (JOINED inheritance)
  ├── Student  ──────────────────── has ─── Bed (allocatedBed)
  ├── Warden
  ├── MaintenanceStaff
  └── Admin

Room ──── 1:N ──── Bed

HostelApplication ── ManyToOne ── Student
                  ── ManyToOne ── Warden (reviewedBy)
                  ── ManyToOne ── Room   (allocated)
                  ── ManyToOne ── Bed    (allocated)

FeePayment ── ManyToOne ── Student
           ── ManyToOne ── Warden (verifiedBy)

Complaint ── ManyToOne ── Student
          ── ManyToOne ── Warden (validatedBy)

MaintenanceTask ── OneToOne  ── Complaint
                ── ManyToOne ── MaintenanceStaff (assignedTo)
                ── ManyToOne ── Warden (assignedBy)

BusPass ── ManyToOne ── Student
        ── ManyToOne ── Admin (approvedBy)

Notification ── ManyToOne ── User (recipient)

Report ── ManyToOne ── User (generatedBy)
```

---

## State Machines (from UML State Diagrams)

### HostelApplication
```
DRAFT → SUBMITTED → UNDER_REVIEW → APPROVED → ROOM_ALLOCATED → COMPLETED
                               ↘→ REJECTED
                               ↘→ WAITLISTED
```

### FeePayment
```
PENDING → PROCESSING → SUCCESS → VERIFIED
                    ↘→ FAILED
PENDING → OVERDUE (via scheduled job — easy to add)
```

### Complaint
```
NEW → UNDER_VALIDATION → ASSIGNED → IN_PROGRESS → RESOLVED
  ↘→ REJECTED (by warden)
```

### MaintenanceTask
```
CREATED → NOTIFIED → ACKNOWLEDGED → IN_PROGRESS → QUALITY_CHECK → COMPLETED
                                 ↘→ PARTS_NEEDED ↗
                                 ↘→ PAUSED      ↗
                  QUALITY_CHECK → REOPENED → IN_PROGRESS
```

### BusPass
```
PENDING → APPROVED → EXPIRED (time-based)
       ↘→ REJECTED
APPROVED → CANCELLED (by student)
```

