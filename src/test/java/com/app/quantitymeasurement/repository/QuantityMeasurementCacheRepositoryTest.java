package com.app.quantitymeasurement.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.app.quantitymeasurement.entity.QuantityDTO.LengthUnit;
import com.app.quantitymeasurement.entity.QuantityDTO;
import com.app.quantitymeasurement.entity.QuantityMeasurementEntity;
import com.app.quantitymeasurement.exception.QuantityMeasurementException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class QuantityMeasurementCacheRepositoryTest {

    @TempDir
    Path folder;

    private File file;

    private final QuantityDTO foot = new QuantityDTO(1.0, LengthUnit.FEET);
    private final QuantityDTO inches = new QuantityDTO(12.0, LengthUnit.INCHES);

    @BeforeEach
    void chooseFile() {
        file = folder.resolve("history.ser").toFile();
    }

    @Test
    void testSave_KeepsRecordsInOrder() {
        QuantityMeasurementCacheRepository repository = new QuantityMeasurementCacheRepository(file);
        repository.save(new QuantityMeasurementEntity(foot, inches, "COMPARE", true));
        repository.save(new QuantityMeasurementEntity(foot, inches, "DIVIDE", 1.0));
        assertEquals("COMPARE", repository.getAllMeasurements().get(0).getOperation());
        assertEquals("DIVIDE", repository.getAllMeasurements().get(1).getOperation());
    }

    @Test
    void testHistory_SurvivesRestart() {
        // each new repository stands for one restart, so the file is appended to twice
        new QuantityMeasurementCacheRepository(file).save(new QuantityMeasurementEntity(foot, inches, "COMPARE", true));
        new QuantityMeasurementCacheRepository(file).save(new QuantityMeasurementEntity(foot, inches, "ADD", "failed"));
        new QuantityMeasurementCacheRepository(file).save(new QuantityMeasurementEntity(foot, inches, "CONVERT", inches));

        QuantityMeasurementCacheRepository reopened = new QuantityMeasurementCacheRepository(file);
        assertEquals(3, reopened.getAllMeasurements().size());
        assertEquals("true", reopened.getAllMeasurements().get(0).getResultString());
        assertTrue(reopened.getAllMeasurements().get(1).isError());
        assertEquals("CONVERT(1.0 FEET, 12.0 INCHES) = 12.0 INCHES", reopened.getAllMeasurements().get(2).toString());
    }

    @Test
    void testGetAllMeasurements_ReturnsCopy() {
        QuantityMeasurementCacheRepository repository = new QuantityMeasurementCacheRepository(file);
        repository.save(new QuantityMeasurementEntity(foot, inches, "COMPARE", true));
        repository.getAllMeasurements().clear();
        assertEquals(1, repository.getAllMeasurements().size());
    }

    @Test
    void testUnreadableFile_IsReported() throws IOException {
        Files.writeString(file.toPath(), "this is not a history file");
        assertThrows(QuantityMeasurementException.class, () -> new QuantityMeasurementCacheRepository(file));
    }

    @Test
    void testSingleton() {
        assertSame(QuantityMeasurementCacheRepository.getInstance(), QuantityMeasurementCacheRepository.getInstance());
    }

    @Test
    void testQueriesAndDeleteAll() {
        QuantityMeasurementCacheRepository repository = new QuantityMeasurementCacheRepository(file);
        repository.save(new QuantityMeasurementEntity(foot, inches, "COMPARE", true));
        repository.save(new QuantityMeasurementEntity(foot, inches, "DIVIDE", 1.0));
        repository.save(new QuantityMeasurementEntity(null, inches, "DIVIDE", "failed"));
        assertEquals(2, repository.getMeasurementsByOperation("DIVIDE").size());
        assertEquals(2, repository.getMeasurementsByType("LengthUnit").size());
        assertEquals(3, repository.getTotalCount());
        assertEquals("no connection pool", repository.getPoolStatistics());

        repository.deleteAll();
        assertEquals(0, repository.getTotalCount());
        assertEquals(0, new QuantityMeasurementCacheRepository(file).getTotalCount());
    }
}
