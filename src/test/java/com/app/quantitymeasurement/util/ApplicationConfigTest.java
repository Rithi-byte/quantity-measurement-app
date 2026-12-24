package com.app.quantitymeasurement.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class ApplicationConfigTest {

    @AfterEach
    void clearProperties() {
        System.clearProperty("app.environment");
        System.clearProperty("db.pool.size");
    }

    @Test
    void testDatabaseConfiguration_LoadedFromProperties() {
        ApplicationConfig config = new ApplicationConfig();
        assertEquals("jdbc:h2:mem:quantity_measurement_test", config.getDbUrl());
        assertEquals("sa", config.getDbUsername());
        assertEquals("", config.getDbPassword());
        assertEquals(3, config.getPoolSize());
    }

    @Test
    void testMissingSetting_UsesDefault() {
        assertEquals("fallback", new ApplicationConfig().get("no.such.key", "fallback"));
    }

    @Test
    void testPropertiesConfiguration_EnvironmentOverride() {
        System.setProperty("app.environment", "staging");
        assertEquals(9, new ApplicationConfig().getPoolSize());
    }

    @Test
    void testPropertiesConfiguration_SystemPropertyOverride() {
        System.setProperty("app.environment", "staging");
        System.setProperty("db.pool.size", "7");
        assertEquals(7, new ApplicationConfig().getPoolSize());
    }

    @Test
    void testInvalidNumber_IsReported() {
        System.setProperty("db.pool.size", "many");
        assertThrows(IllegalArgumentException.class, () -> new ApplicationConfig().getPoolSize());
    }
}
