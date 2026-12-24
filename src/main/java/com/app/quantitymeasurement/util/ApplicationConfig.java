package com.app.quantitymeasurement.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

// Reads application.properties. A setting is looked up in this order:
// 1. system property, 2. value for the current environment, 3. plain value, 4. the default given by the caller
public class ApplicationConfig {

    private static final String FILE = "application.properties";

    private final Properties properties = new Properties();

    public ApplicationConfig() {
        try (InputStream in = ApplicationConfig.class.getClassLoader().getResourceAsStream(FILE)) {
            if (in != null) {
                properties.load(in);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + FILE, e);
        }
    }

    public String get(String key, String defaultValue) {
        String environment = System.getProperty("app.environment", properties.getProperty("app.environment"));
        String environmentKey = environment + "." + key;
        String[] choices = {
            System.getProperty(environmentKey),
            System.getProperty(key),
            properties.getProperty(environmentKey),
            properties.getProperty(key)
        };
        for (String choice : choices) {
            if (choice != null) {
                return choice.trim();
            }
        }
        return defaultValue;
    }

    public int getInt(String key, int defaultValue) {
        String value = get(key, String.valueOf(defaultValue));
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(key + " must be a whole number, but was " + value, e);
        }
    }

    public String getRepositoryType() {
        return get("repository.type", "database");
    }

    public String getDbUrl() {
        return get("db.url", "jdbc:h2:./quantity_measurement_db");
    }

    public String getDbUsername() {
        return get("db.username", "sa");
    }

    public String getDbPassword() {
        return get("db.password", "");
    }

    public int getPoolSize() {
        return getInt("db.pool.size", 5);
    }

    public int getPoolTimeoutMillis() {
        return getInt("db.pool.timeout.ms", 3000);
    }
}
