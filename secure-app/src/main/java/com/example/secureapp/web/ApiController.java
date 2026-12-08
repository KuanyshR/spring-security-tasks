package com.example.secureapp.web;

import com.example.secureapp.security.LoginAttemptService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@RestController
public class ApiController {

    private final LoginAttemptService attempts;

    public ApiController(LoginAttemptService attempts) {
        this.attempts = attempts;
    }

    /** Requires VIEW_INFO. */
    @GetMapping("/info")
    public Map<String, Object> info() {
        Runtime rt = Runtime.getRuntime();
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("application", "MVC application");
        stats.put("randomNumber", ThreadLocalRandom.current().nextInt(1, 1001));
        stats.put("requestId", UUID.randomUUID().toString());
        stats.put("serverTime", Instant.now().toString());
        stats.put("usedMemoryMb", (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024));
        return stats;
    }

    /** Public. */
    @GetMapping("/about")
    public Map<String, String> about() {
        return Map.of(
                "application", "MVC application",
                "description", "Public endpoint - no authentication required");
    }

    /** Requires VIEW_ADMIN. */
    @GetMapping("/admin")
    public Map<String, String> admin() {
        return Map.of("message", "Welcome to the admin area");
    }

    /** Requires VIEW_ADMIN (covered by /admin/**). */
    @GetMapping("/admin/blocked-users")
    public List<LoginAttemptService.BlockedUser> blockedUsers() {
        return attempts.blockedUsers();
    }
}
