package com.hms.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * ============================================================
 * SINGLETON PATTERN (Creational) – Application Configuration
 * ============================================================
 *
 * @Component + Spring IoC = Spring-managed Singleton.
 * There is exactly ONE instance of AppConfig in the entire application.
 * Any bean can @Autowire it; Spring always injects the same instance.
 *
 * WHY SINGLETON HERE:
 *   - Configuration values are read-only after startup.
 *   - Shared across all services (JwtUtil, SecurityConfig, etc.)
 *   - Avoids repeatedly reading properties files.
 *
 * PRINCIPLE: SRP – this class is ONLY responsible for holding config values.
 * PRINCIPLE: DIP – services inject AppConfig (interface via Spring), not
 *   hard-coded string literals.
 */
@Component
@Getter
public class AppConfig {

    // ---- JWT -----------------------------------------------
    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration-ms}")
    private long jwtExpirationMs;

    // ---- Application meta ----------------------------------
    @Value("${spring.application.name}")
    private String applicationName;

    // ---- Demonstrate Singleton: log instantiation ----------
    public AppConfig() {
        // In a pure Singleton (non-Spring), you'd use a private constructor.
        // With Spring @Component, the container ensures single instantiation.
        System.out.println("[Singleton] AppConfig instantiated — only once per JVM run.");
    }
}
