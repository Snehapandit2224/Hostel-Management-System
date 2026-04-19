package com.hms.config;

import com.hms.entity.*;
import com.hms.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * DataSeeder – seeds demo data on startup.
 * Runs only if no users exist (idempotent).
 *
 * Demo credentials:
 *   admin    / admin123   → ROLE_ADMIN
 *   warden1  / warden123  → ROLE_WARDEN
 *   staff1   / staff123   → ROLE_MAINTENANCE_STAFF
 *   student1 / student123 → ROLE_STUDENT
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepo;
    private final AdminRepository adminRepo;
    private final WardenRepository wardenRepo;
    private final MaintenanceStaffRepository staffRepo;
    private final StudentRepository studentRepo;
    private final RoomRepository roomRepo;
    private final BedRepository bedRepo;
    private final BusRouteRepository busRouteRepo;
    private final BusRepository busRepo;
    private final HostelApplicationRepository applicationRepo;
    private final ComplaintRepository complaintRepo;
    private final MaintenanceTaskRepository taskRepo;
    private final FeePaymentRepository feePaymentRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepo.count() > 0) {
            log.info("[Seeder] Data already present, skipping seed.");
            return;
        }
        seedAdmin();
        seedWarden();
        seedStaff();
        seedStudents();
        seedRoomsAndBeds();
        seedComplaints();
        seedMaintenanceTasks();
        seedBusRoutesAndBuses();
        log.info("[Seeder] ✅ Demo data seeded successfully.");
    }

    private void seedAdmin() {
        Admin admin = new Admin();
        admin.setUsername("admin");
        admin.setEmail("admin@hms.edu");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole(User.Role.ADMIN);
        admin.setFullName("System Administrator");
        admin.setEmployeeId("ADMIN-001");
        adminRepo.save(admin);
        log.info("[Seeder] Admin created: admin / admin123");
    }

    private void seedWarden() {
        Warden w = new Warden();
        w.setUsername("warden1");
        w.setEmail("warden1@hms.edu");
        w.setPassword(passwordEncoder.encode("warden123"));
        w.setRole(User.Role.WARDEN);
        w.setFullName("Dr. Ramesh Kumar");
        w.setEmployeeId("W-001");
        w.setAssignedBlock("A");
        w.setPhoneNumber("9876543210");
        wardenRepo.save(w);
        log.info("[Seeder] Warden created: warden1 / warden123");
    }

    private void seedStaff() {
        MaintenanceStaff s = new MaintenanceStaff();
        s.setUsername("staff1");
        s.setEmail("staff1@hms.edu");
        s.setPassword(passwordEncoder.encode("staff123"));
        s.setRole(User.Role.MAINTENANCE_STAFF);
        s.setFullName("Suresh Electrician");
        s.setEmployeeId("MS-001");
        s.setSpecialization("ELECTRICAL");
        s.setPhoneNumber("9876500001");
        staffRepo.save(s);

        MaintenanceStaff s2 = new MaintenanceStaff();
        s2.setUsername("staff2");
        s2.setEmail("staff2@hms.edu");
        s2.setPassword(passwordEncoder.encode("staff123"));
        s2.setRole(User.Role.MAINTENANCE_STAFF);
        s2.setFullName("Mohan Plumber");
        s2.setEmployeeId("MS-002");
        s2.setSpecialization("PLUMBING");
        s2.setPhoneNumber("9876500002");
        staffRepo.save(s2);

        log.info("[Seeder] Maintenance staff created: staff1, staff2 / staff123");
    }

    private void seedStudents() {
        Student[] students = {
            makeStudent("student1", "student1@pes.edu", "PES1UG23CS574",
                    "Siansha Bhushan", "CS", 6, "9900000001"),
            makeStudent("student2", "student2@pes.edu", "PES1UG23CS583",
                    "Sneha Pandit", "CS", 6, "9900000002"),
            makeStudent("student3", "student3@pes.edu", "PES1UG23CS592",
                    "Sreejata Maity", "CS", 6, "9900000003"),
            makeStudent("student4", "student4@pes.edu", "PES1UG23CS594",
                    "Sri Sucheta", "CS", 6, "9900000004"),
        };
        for (Student s : students) studentRepo.save(s);
        log.info("[Seeder] 4 students created: student1–student4 / student123");
    }

    private Student makeStudent(String username, String email, String usn,
                                 String name, String dept, int sem, String phone) {
        Student s = new Student();
        s.setUsername(username);
        s.setEmail(email);
        s.setPassword(passwordEncoder.encode("student123"));
        s.setRole(User.Role.STUDENT);
        s.setUsn(usn);
        s.setFullName(name);
        s.setDepartment(dept);
        s.setSemester(sem);
        s.setPhoneNumber(phone);
        return s;
    }

    private void seedRoomsAndBeds() {
        // Block A – 3 rooms
        for (int i = 1; i <= 3; i++) {
            Room room = new Room();
            room.setRoomNumber("A-10" + i);
            room.setBlock("A");
            room.setFloor(1);
            room.setCapacity(3);
            room.setRoomType(Room.RoomType.TRIPLE);
            room.setStatus(Room.RoomStatus.AVAILABLE);
            room = roomRepo.save(room);

            for (int b = 1; b <= 3; b++) {
                Bed bed = new Bed();
                bed.setRoom(room);
                bed.setBedLabel("BED-" + b);
                bed.setStatus(Bed.BedStatus.AVAILABLE);
                bedRepo.save(bed);
            }
        }

        // Block B – 2 double rooms
        for (int i = 1; i <= 2; i++) {
            Room room = new Room();
            room.setRoomNumber("B-10" + i);
            room.setBlock("B");
            room.setFloor(1);
            room.setCapacity(2);
            room.setRoomType(Room.RoomType.DOUBLE);
            room.setStatus(Room.RoomStatus.AVAILABLE);
            room = roomRepo.save(room);

            for (int b = 1; b <= 2; b++) {
                Bed bed = new Bed();
                bed.setRoom(room);
                bed.setBedLabel("BED-" + b);
                bed.setStatus(Bed.BedStatus.AVAILABLE);
                bedRepo.save(bed);
            }
        }
        log.info("[Seeder] 5 rooms + 13 beds created (Block A & B, labels: BED-1, BED-2, etc)");
    }

    private void seedApplications() {
        // Get seeded students
        Student student2 = studentRepo.findByUsername("student2").get();
        Student student3 = studentRepo.findByUsername("student3").get();

        // Application 1: Sneha Pandit - APPROVED (ready for room allocation)
        HostelApplication app1 = new HostelApplication();
        app1.setStudent(student2);
        app1.setPreferredBlock("A");
        app1.setPreferredRoomType("DOUBLE");
        app1.setStatus(HostelApplication.ApplicationStatus.APPROVED);
        app1.setCreatedAt(java.time.LocalDateTime.now());
        app1.setReviewedBy(wardenRepo.findByUsername("warden1").get());
        app1.setReviewedAt(java.time.LocalDateTime.now());
        applicationRepo.save(app1);

        // Application 2: Sreejata Maity - UNDER_REVIEW
        HostelApplication app2 = new HostelApplication();
        app2.setStudent(student3);
        app2.setPreferredBlock("A");
        app2.setPreferredRoomType("TRIPLE");
        app2.setStatus(HostelApplication.ApplicationStatus.UNDER_REVIEW);
        app2.setCreatedAt(java.time.LocalDateTime.now());
        applicationRepo.save(app2);

        log.info("[Seeder] 2 demo applications created (APPROVED, UNDER_REVIEW)");
    }

    private void seedComplaints() {
        Student student1 = studentRepo.findByUsername("student1").get();
        Warden warden = wardenRepo.findByUsername("warden1").get();
        
        // Demo complaint 1: NEW - for testing full workflow
        Complaint c1 = new Complaint();
        c1.setTitle("Water Leakage in Room");
        c1.setDescription("There's continuous water leakage from the ceiling in my room. Needs urgent repair.");
        c1.setCategory(Complaint.ComplaintCategory.PLUMBING);
        c1.setPriority(Complaint.Priority.HIGH);
        c1.setLocation("Block A, Room A-101");
        c1.setStudent(student1);
        c1.setStatus(Complaint.ComplaintStatus.NEW);
        complaintRepo.save(c1);

        // Demo complaint 2: UNDER_VALIDATION - for testing direct assignment
        Complaint c2 = new Complaint();
        c2.setTitle("Broken Window Latch");
        c2.setDescription("The window latch in my room is broken and won't stay closed.");
        c2.setCategory(Complaint.ComplaintCategory.FURNITURE);
        c2.setPriority(Complaint.Priority.MEDIUM);
        c2.setLocation("Block B, Room B-102");
        c2.setStudent(student1);
        c2.setStatus(Complaint.ComplaintStatus.UNDER_VALIDATION);
        c2.setValidatedBy(warden);
        c2.setValidatedAt(java.time.LocalDateTime.now());
        complaintRepo.save(c2);

        log.info("[Seeder] 2 demo complaints created (1 NEW, 1 UNDER_VALIDATION)");
    }

    private void seedMaintenanceTasks() {
        // Don't auto-create tasks in seeder.
        // Tasks are created when warden explicitly assigns complaints to staff via UI.
        log.info("[Seeder] Tasks will be created during complaint assignment workflow (not seeded)");
    }

    private void seedFees() {
        Student student2 = studentRepo.findByUsername("student2").orElse(null);
        Student student3 = studentRepo.findByUsername("student3").orElse(null);
        Student student4 = studentRepo.findByUsername("student4").orElse(null);

        if (student2 == null) return;  // Guard against incomplete seeding

        // Student 2: Accommodation paid, Mess & Maintenance unpaid
        createFee(student2, FeePayment.FeeType.ACCOMMODATION, FeePayment.FeeCategory.COMPULSORY,
                new java.math.BigDecimal("50000"), FeePayment.PaymentStatus.SUCCESS);
        createFee(student2, FeePayment.FeeType.MESS, FeePayment.FeeCategory.COMPULSORY,
                new java.math.BigDecimal("30000"), FeePayment.PaymentStatus.PENDING);
        createFee(student2, FeePayment.FeeType.MAINTENANCE, FeePayment.FeeCategory.COMPULSORY,
                new java.math.BigDecimal("5000"), FeePayment.PaymentStatus.PENDING);

        // Student 3: No fees paid (all pending)
        createFee(student3, FeePayment.FeeType.ACCOMMODATION, FeePayment.FeeCategory.COMPULSORY,
                new java.math.BigDecimal("50000"), FeePayment.PaymentStatus.PENDING);
        createFee(student3, FeePayment.FeeType.MESS, FeePayment.FeeCategory.COMPULSORY,
                new java.math.BigDecimal("30000"), FeePayment.PaymentStatus.PENDING);
        createFee(student3, FeePayment.FeeType.MAINTENANCE, FeePayment.FeeCategory.COMPULSORY,
                new java.math.BigDecimal("5000"), FeePayment.PaymentStatus.PENDING);
        // Conditional bus pass (not opted)
        createFee(student3, FeePayment.FeeType.BUS_PASS, FeePayment.FeeCategory.CONDITIONAL,
                new java.math.BigDecimal("10000"), FeePayment.PaymentStatus.PENDING);

        // Student 4: All paid + some optional
        createFee(student4, FeePayment.FeeType.ACCOMMODATION, FeePayment.FeeCategory.COMPULSORY,
                new java.math.BigDecimal("50000"), FeePayment.PaymentStatus.VERIFIED);
        createFee(student4, FeePayment.FeeType.MESS, FeePayment.FeeCategory.COMPULSORY,
                new java.math.BigDecimal("30000"), FeePayment.PaymentStatus.VERIFIED);
        createFee(student4, FeePayment.FeeType.MAINTENANCE, FeePayment.FeeCategory.COMPULSORY,
                new java.math.BigDecimal("5000"), FeePayment.PaymentStatus.VERIFIED);
        createFee(student4, FeePayment.FeeType.MISCELLANEOUS, FeePayment.FeeCategory.OPTIONAL,
                new java.math.BigDecimal("2000"), FeePayment.PaymentStatus.PENDING);

        log.info("[Seeder] ✅ Demo fees seeded for 3 students");
    }

    private void createFee(Student student, FeePayment.FeeType type, FeePayment.FeeCategory category,
                          java.math.BigDecimal amount, FeePayment.PaymentStatus status) {
        FeePayment fp = new FeePayment();
        fp.setStudent(student);
        fp.setFeeType(type.name());
        fp.setCategory(category);
        fp.setAmount(amount);
        fp.setStatus(status);
        fp.setSemester("SEM_6");
        fp.setDueDate(java.time.LocalDate.now().plusMonths(3));
        feePaymentRepo.save(fp);
    }

    private void seedBusRoutesAndBuses() {
        if (busRouteRepo.count() > 0 || busRepo.count() > 0) {
            log.info("[Seeder] Bus routes already present, skipping bus seed.");
            return;
        }

        seedRouteWithBuses("BMTC-400E", "Silk Board to PES RR Nagar", "Silk Board Junction", "PES University RR Nagar", "45 mins",
                new String[]{"KA-01-F-4001", "KA-01-F-4002", "KA-01-F-4003"}, new int[]{45, 45, 40}, new int[]{32, 45, 18});

        seedRouteWithBuses("BMTC-500D", "Kengeri to PES RR Nagar", "Kengeri Satellite Town", "PES University RR Nagar", "35 mins",
                new String[]{"KA-01-F-5001", "KA-01-F-5002"}, new int[]{42, 40}, new int[]{21, 0});

        seedRouteWithBuses("BMTC-401K", "Banashankari to PES RR Nagar", "Banashankari Bus Station", "PES University RR Nagar", "50 mins",
                new String[]{"KA-01-F-4011", "KA-01-F-4012"}, new int[]{50, 48}, new int[]{12, 47});

        log.info("[Seeder] Seeded 3 routes and 7 buses for PES connectivity.");
    }

    private void seedRouteWithBuses(String code, String name, String from, String to, String duration,
                                    String[] busNumbers, int[] capacities, int[] occupiedSeats) {
        BusRoute route = new BusRoute();
        route.setRouteCode(code);
        route.setRouteName(name);
        route.setFromStop(from);
        route.setToStop(to);
        route.setEstimatedDuration(duration);
        route.setActive(true);
        route = busRouteRepo.save(route);

        for (int i = 0; i < busNumbers.length; i++) {
            Bus bus = new Bus();
            bus.setBusRoute(route);
            bus.setBusNumber(busNumbers[i]);
            bus.setCapacity(capacities[i]);
            bus.setOccupiedSeats(occupiedSeats[i]);
            bus.setActive(true);
            busRepo.save(bus);
        }
    }
}
