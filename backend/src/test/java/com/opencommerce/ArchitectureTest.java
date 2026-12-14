package com.opencommerce;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ArchitectureTest {
    @Test void verifiesModuleBoundaries() {
        ApplicationModules.of(OpenCommerceApplication.class).verify();
    }
}
