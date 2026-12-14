package com.opencommerce;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;

class HealthControllerTest {
    @Test void reportsUnavailableWhenDatabaseIsDown() {
        HealthIndicator indicator = mock(HealthIndicator.class);
        when(indicator.health()).thenReturn(Health.down().build());
        var response = new HealthController(indicator).health();
        assertThat(response.getStatusCode().value()).isEqualTo(503);
        assertThat(response.getBody()).containsEntry("status", "DOWN");
    }
}
