package com.opencommerce;

import java.util.Map;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.boot.actuate.health.Status;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class HealthController {
    private final HealthIndicator dbHealthIndicator;

    HealthController(@Qualifier("applicationDatabaseHealthIndicator") HealthIndicator dbHealthIndicator) {
        this.dbHealthIndicator = dbHealthIndicator;
    }

    @GetMapping("/health")
    ResponseEntity<Map<String, String>> health() {
        boolean healthy = Status.UP.equals(dbHealthIndicator.health().getStatus());
        return ResponseEntity.status(healthy ? 200 : 503).body(Map.of("status", healthy ? "OK" : "DOWN"));
    }
}
