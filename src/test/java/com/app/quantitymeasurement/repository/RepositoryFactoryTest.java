package com.app.quantitymeasurement.repository;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.app.quantitymeasurement.util.ApplicationConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class RepositoryFactoryTest {

    @AfterEach
    void clearProperty() {
        System.clearProperty("repository.type");
    }

    @Test
    void testRepositoryFactory_CreateDatabaseRepository() {
        IQuantityMeasurementRepository repository = RepositoryFactory.create(new ApplicationConfig());
        assertInstanceOf(QuantityMeasurementDatabaseRepository.class, repository);
        repository.releaseResources();
    }

    @Test
    void testRepositoryFactory_CreateCacheRepository() {
        System.setProperty("repository.type", "cache");
        assertInstanceOf(QuantityMeasurementCacheRepository.class, RepositoryFactory.create(new ApplicationConfig()));
    }

    @Test
    void testRepositoryFactory_UnknownType() {
        System.setProperty("repository.type", "paper");
        assertThrows(IllegalArgumentException.class, () -> RepositoryFactory.create(new ApplicationConfig()));
    }
}
