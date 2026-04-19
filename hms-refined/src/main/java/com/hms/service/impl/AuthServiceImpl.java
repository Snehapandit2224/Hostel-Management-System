package com.hms.service.impl;

import com.hms.config.JwtUtil;
import com.hms.dto.request.LoginRequestDTO;
import com.hms.dto.request.RegisterRequestDTO;
import com.hms.dto.response.AuthResponseDTO;
import com.hms.dto.response.UserResponseDTO;
import com.hms.entity.*;
import com.hms.exception.ResourceNotFoundException;
import com.hms.observer.EventPayload;
import com.hms.observer.EventPublisher;
import com.hms.observer.HmsEvent;
import com.hms.repository.*;
import com.hms.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * AuthServiceImpl – handles registration and login.
 *
 * SRP: Only authentication/registration logic lives here.
 * DIP: Depends on interfaces (repositories, JwtUtil) not concrete impls.
 *
 * SINGLETON: Spring manages one instance of this service.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final WardenRepository wardenRepository;
    private final MaintenanceStaffRepository staffRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final EventPublisher eventPublisher;

    @Override
    @Transactional
    public AuthResponseDTO register(RegisterRequestDTO req) {
        User saved = createAndPersistUser(req);
        String token = jwtUtil.generateToken(saved.getUsername(), saved.getRole().name());
        log.info("[Auth] Registered new {} : {}", saved.getRole(), req.getUsername());
        return buildAuthResponse(token, saved, saved.getRole().name());
    }

    @Override
    @Transactional
    public UserResponseDTO createUserByAdmin(RegisterRequestDTO req) {
        User saved = createAndPersistUser(req);
        log.info("[Auth][Admin] Created new {} user: {}", saved.getRole(), saved.getUsername());

        // Notify only the newly created user account.
        eventPublisher.publish(HmsEvent.USER_ACCOUNT_CREATED, EventPayload.builder()
                .entityId(saved.getId())
                .recipientId(saved.getId())
                .message("Your account has been created by admin. Username: " + saved.getUsername())
                .referenceType("USER")
                .build());

        return buildUserResponse(saved);
    }

    private User createAndPersistUser(RegisterRequestDTO req) {
        if (req.getUsername() == null || req.getUsername().isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }
        if (req.getEmail() == null || req.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (req.getPassword() == null || req.getPassword().length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }
        if (req.getFullName() == null || req.getFullName().isBlank()) {
            throw new IllegalArgumentException("Full name is required");
        }

        if (userRepository.existsByUsername(req.getUsername())) {
            throw new IllegalArgumentException("Username already taken: " + req.getUsername());
        }
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email already registered: " + req.getEmail());
        }

        User.Role role;
        try {
            role = User.Role.valueOf(req.getRole().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid role: " + req.getRole());
        }

        if (role == User.Role.STUDENT) {
            if (req.getUsn() == null || req.getUsn().isBlank()) {
                throw new IllegalArgumentException("USN is required for student accounts");
            }
            if (studentRepository.existsByUsn(req.getUsn())) {
                throw new IllegalArgumentException("USN already exists: " + req.getUsn());
            }
            if (req.getSemester() <= 0) {
                throw new IllegalArgumentException("Semester must be greater than 0 for student accounts");
            }
        } else {
            if (req.getEmployeeId() == null || req.getEmployeeId().isBlank()) {
                throw new IllegalArgumentException("Employee ID is required for non-student accounts");
            }
        }

        if (role == User.Role.WARDEN && (req.getAssignedBlock() == null || req.getAssignedBlock().isBlank())) {
            throw new IllegalArgumentException("Assigned block is required for warden accounts");
        }
        if (role == User.Role.MAINTENANCE_STAFF && (req.getSpecialization() == null || req.getSpecialization().isBlank())) {
            throw new IllegalArgumentException("Specialization is required for maintenance staff accounts");
        }

        String encodedPassword = passwordEncoder.encode(req.getPassword());

        User saved = switch (role) {
            case STUDENT           -> createStudent(req, encodedPassword);
            case WARDEN            -> createWarden(req, encodedPassword);
            case MAINTENANCE_STAFF -> createStaff(req, encodedPassword);
            case ADMIN             -> createAdmin(req, encodedPassword);
        };

        return saved;
    }

    @Override
    public AuthResponseDTO login(LoginRequestDTO req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));

        User user = userRepository.findByUsername(req.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());
        log.info("[Auth] Login success: {}", req.getUsername());
        return buildAuthResponse(token, user, user.getRole().name());
    }

    /**
     * Returns enriched current-user data sufficient for a UI dashboard.
     * FRONTEND-READINESS: fullName is resolved from subtype for display.
     */
    @Override
    public UserResponseDTO getCurrentUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        return buildUserResponse(user);
    }

    // ── Private helpers ─────────────────────────────────────

    private Student createStudent(RegisterRequestDTO req, String encodedPwd) {
        Student s = new Student();
        s.setUsername(req.getUsername());
        s.setEmail(req.getEmail());
        s.setPassword(encodedPwd);
        s.setRole(User.Role.STUDENT);
        s.setFullName(req.getFullName());
        s.setUsn(req.getUsn() != null ? req.getUsn() : "");
        s.setDepartment(req.getDepartment());
        s.setSemester(req.getSemester());
        s.setPhoneNumber(req.getPhoneNumber());
        s.setParentPhoneNumber(req.getParentPhoneNumber());
        return studentRepository.save(s);
    }

    private Warden createWarden(RegisterRequestDTO req, String encodedPwd) {
        Warden w = new Warden();
        w.setUsername(req.getUsername());
        w.setEmail(req.getEmail());
        w.setPassword(encodedPwd);
        w.setRole(User.Role.WARDEN);
        w.setFullName(req.getFullName());
        w.setEmployeeId(req.getEmployeeId());
        w.setAssignedBlock(req.getAssignedBlock());
        w.setPhoneNumber(req.getPhoneNumber());
        return wardenRepository.save(w);
    }

    private MaintenanceStaff createStaff(RegisterRequestDTO req, String encodedPwd) {
        MaintenanceStaff ms = new MaintenanceStaff();
        ms.setUsername(req.getUsername());
        ms.setEmail(req.getEmail());
        ms.setPassword(encodedPwd);
        ms.setRole(User.Role.MAINTENANCE_STAFF);
        ms.setFullName(req.getFullName());
        ms.setEmployeeId(req.getEmployeeId());
        ms.setSpecialization(req.getSpecialization());
        ms.setPhoneNumber(req.getPhoneNumber());
        return staffRepository.save(ms);
    }

    private Admin createAdmin(RegisterRequestDTO req, String encodedPwd) {
        Admin a = new Admin();
        a.setUsername(req.getUsername());
        a.setEmail(req.getEmail());
        a.setPassword(encodedPwd);
        a.setRole(User.Role.ADMIN);
        a.setFullName(req.getFullName());
        a.setEmployeeId(req.getEmployeeId());
        a.setPhoneNumber(req.getPhoneNumber());
        return adminRepository.save(a);
    }

    private AuthResponseDTO buildAuthResponse(String token, User user, String role) {
        return AuthResponseDTO.builder()
                .token(token)
                .tokenType("Bearer")
                .username(user.getUsername())
                .role(role)
                .userId(user.getId())
                .build();
    }

    /**
     * Resolve fullName from concrete subtype.
     * Avoids casting issues while keeping UserResponseDTO UI-friendly.
     */
    private UserResponseDTO buildUserResponse(User user) {
        String fullName = switch (user.getRole()) {
            case STUDENT           -> studentRepository.findByUsername(user.getUsername())
                                          .map(Student::getFullName).orElse(null);
            case WARDEN            -> wardenRepository.findByUsername(user.getUsername())
                                          .map(Warden::getFullName).orElse(null);
            case MAINTENANCE_STAFF -> staffRepository.findByUsername(user.getUsername())
                                          .map(MaintenanceStaff::getFullName).orElse(null);
            case ADMIN             -> adminRepository.findByUsername(user.getUsername())
                                          .map(Admin::getFullName).orElse(null);
        };

        return UserResponseDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().name())
                .active(user.isActive())
                .fullName(fullName)
                .build();
    }
}
