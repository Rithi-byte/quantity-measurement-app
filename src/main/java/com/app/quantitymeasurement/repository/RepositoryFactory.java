package com.app.quantitymeasurement.repository;

import com.app.quantitymeasurement.util.ApplicationConfig;
import com.app.quantitymeasurement.util.ConnectionPool;

// Picks the repository named in repository.type.
public final class RepositoryFactory {

    private RepositoryFactory() {
    }

    public static IQuantityMeasurementRepository create(ApplicationConfig config) {
        String type = config.getRepositoryType();
        return switch (type) {
            case "cache" -> QuantityMeasurementCacheRepository.getInstance();
            case "database" -> new QuantityMeasurementDatabaseRepository(new ConnectionPool(config));
            default -> throw new IllegalArgumentException(
                    "repository.type must be cache or database, but was " + type);
        };
    }
}
