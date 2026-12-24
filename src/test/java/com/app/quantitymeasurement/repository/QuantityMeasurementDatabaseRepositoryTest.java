package com.app.quantitymeasurement.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.app.quantitymeasurement.entity.QuantityDTO;
import com.app.quantitymeasurement.entity.QuantityDTO.LengthUnit;
import com.app.quantitymeasurement.entity.QuantityDTO.WeightUnit;
import com.app.quantitymeasurement.entity.QuantityMeasurementEntity;
import com.app.quantitymeasurement.exception.DatabaseException;
import com.app.quantitymeasurement.util.ConnectionPool;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class QuantityMeasurementDatabaseRepositoryTest {

    private final QuantityDTO foot = new QuantityDTO(1.0, LengthUnit.FEET);
    private final QuantityDTO inches = new QuantityDTO(12.0, LengthUnit.INCHES);
    private final QuantityDTO kilogram = new QuantityDTO(1.0, WeightUnit.KILOGRAM);

    private ConnectionPool pool;
    private QuantityMeasurementDatabaseRepository repository;

    // the database is in memory and disappears when the pool closes, so every test starts empty
    @BeforeEach
    void openDatabase() {
        pool = new ConnectionPool("jdbc:h2:mem:repository_test", "sa", "", 3, 5000);
        repository = new QuantityMeasurementDatabaseRepository(pool);
    }

    @AfterEach
    void closeDatabase() {
        repository.releaseResources();
    }

    private void execute(String sql) throws SQLException {
        Connection connection = pool.acquire();
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } finally {
            pool.release(connection);
        }
    }

    // the first column of every row
    private List<String> query(String sql) throws SQLException {
        Connection connection = pool.acquire();
        try (Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery(sql)) {
            List<String> found = new ArrayList<>();
            while (rows.next()) {
                found.add(rows.getString(1));
            }
            return found;
        } finally {
            pool.release(connection);
        }
    }

    @Test
    void testDatabaseSchema_TablesCreated() throws SQLException {
        List<String> tables = query(
                "SELECT LOWER(table_name) FROM information_schema.tables WHERE table_schema = 'PUBLIC'");
        assertTrue(tables.containsAll(List.of("quantity_measurement_entity", "quantity_measurement_history")));
        List<String> indexes = query("SELECT LOWER(index_name) FROM information_schema.indexes");
        assertTrue(indexes.containsAll(List.of(
                "idx_measurement_operation", "idx_measurement_type", "idx_measurement_created_at")));
    }

    @Test
    void testDatabaseRepository_SaveEntity() {
        QuantityMeasurementEntity saved = new QuantityMeasurementEntity(foot, inches, "ADD", inches);
        repository.save(saved);

        QuantityMeasurementEntity found = repository.getAllMeasurements().get(0);
        assertEquals(1.0, found.getThisValue());
        assertEquals("FEET", found.getThisUnit());
        assertEquals("LengthUnit", found.getThisMeasurementType());
        assertEquals(12.0, found.getThatValue());
        assertEquals("INCHES", found.getThatUnit());
        assertEquals("LengthUnit", found.getThatMeasurementType());
        assertEquals("ADD", found.getOperation());
        assertEquals(12.0, found.getResultValue());
        assertEquals("INCHES", found.getResultUnit());
        assertEquals("LengthUnit", found.getResultMeasurementType());
        assertNull(found.getResultString());
        assertNull(found.getErrorMessage());
    }

    @Test
    void testDatabaseRepository_SaveError() {
        repository.save(new QuantityMeasurementEntity(foot, null, "ADD", "Quantity cannot be null"));
        QuantityMeasurementEntity found = repository.getAllMeasurements().get(0);
        assertTrue(found.isError());
        assertEquals("Quantity cannot be null", found.getErrorMessage());
        assertNull(found.getThatValue());
        assertNull(found.getResultValue());
    }

    @Test
    void testParameterizedQuery_DateTimeHandling() {
        QuantityMeasurementEntity saved = new QuantityMeasurementEntity(foot, inches, "COMPARE", true);
        repository.save(saved);
        assertNotNull(saved.getCreatedAt());
        assertEquals(saved.getCreatedAt(), repository.getAllMeasurements().get(0).getCreatedAt());
    }

    @Test
    void testDatabaseRepository_Queries() {
        repository.save(new QuantityMeasurementEntity(foot, inches, "COMPARE", true));
        repository.save(new QuantityMeasurementEntity(foot, inches, "ADD", foot));
        repository.save(new QuantityMeasurementEntity(kilogram, kilogram, "ADD", kilogram));
        assertEquals(3, repository.getAllMeasurements().size());
        assertEquals(2, repository.getMeasurementsByOperation("ADD").size());
        assertEquals(1, repository.getMeasurementsByType("WeightUnit").size());
        assertEquals(3, repository.getTotalCount());
    }

    @Test
    void testDatabaseRepository_DeleteAll() throws SQLException {
        repository.save(new QuantityMeasurementEntity(foot, inches, "COMPARE", true));
        repository.deleteAll();
        assertEquals(0, repository.getTotalCount());
        assertEquals(List.of("0"), query("SELECT COUNT(*) FROM quantity_measurement_history"));
    }

    @Test
    void testHistory_RecordsEachOutcome() throws SQLException {
        repository.save(new QuantityMeasurementEntity(foot, inches, "COMPARE", true));
        repository.save(new QuantityMeasurementEntity(foot, kilogram, "ADD", "different categories"));
        assertEquals(List.of("SUCCESS", "FAILED"),
                query("SELECT status FROM quantity_measurement_history ORDER BY id"));
    }

    @Test
    void testH2TestDatabase_IsolationBetweenTests() {
        assertEquals(0, repository.getTotalCount());
    }

    @Test
    void testSQLInjectionPrevention() {
        repository.save(new QuantityMeasurementEntity(foot, inches, "ADD", foot));
        assertEquals(0, repository.getMeasurementsByOperation("ADD' OR '1'='1").size());
        String attack = "ADD'; DROP TABLE quantity_measurement_history; --";
        assertEquals(0, repository.getMeasurementsByOperation(attack).size());
        assertEquals(0, repository.getMeasurementsByType(attack).size());
        // the tables are still there and still work
        repository.save(new QuantityMeasurementEntity(foot, inches, "ADD", foot));
        assertEquals(2, repository.getTotalCount());
    }

    @Test
    void testTransactionRollback_OnError() throws SQLException {
        // without the history table the second insert of save() fails, so the first must be undone
        execute("DROP TABLE quantity_measurement_history");
        assertThrows(DatabaseException.class,
                () -> repository.save(new QuantityMeasurementEntity(foot, inches, "ADD", foot)));
        assertEquals(0, repository.getTotalCount());
    }

    @Test
    void testDatabaseException_CustomException() throws SQLException {
        execute("DROP TABLE quantity_measurement_history");
        execute("DROP TABLE quantity_measurement_entity");
        DatabaseException error = assertThrows(DatabaseException.class, repository::getAllMeasurements);
        assertTrue(error.getMessage().startsWith("Could not read the measurements"));
        assertTrue(error.getCause() instanceof SQLException);
    }

    @Test
    void testResourceCleanup_ConnectionReturnedToPool() throws SQLException {
        assertEquals("active=0, idle=3, size=3", repository.getPoolStatistics());
        repository.save(new QuantityMeasurementEntity(foot, inches, "ADD", foot));
        repository.getAllMeasurements();
        execute("DROP TABLE quantity_measurement_history");
        assertThrows(DatabaseException.class,
                () -> repository.save(new QuantityMeasurementEntity(foot, inches, "ADD", foot)));
        assertEquals("active=0, idle=3, size=3", repository.getPoolStatistics());
    }

    @Test
    void testDatabaseRepository_ConcurrentAccess() throws Exception {
        // 8 threads share 3 connections
        ExecutorService threads = Executors.newFixedThreadPool(8);
        List<Future<?>> tasks = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            tasks.add(threads.submit(() -> {
                for (int n = 0; n < 25; n++) {
                    repository.save(new QuantityMeasurementEntity(foot, inches, "ADD", foot));
                }
            }));
        }
        for (Future<?> task : tasks) {
            task.get();
        }
        threads.shutdown();
        assertEquals(200, repository.getTotalCount());
        assertEquals("active=0, idle=3, size=3", repository.getPoolStatistics());
    }

    @Test
    void testDatabaseRepository_LargeDataSet() {
        for (int i = 0; i < 1200; i++) {
            repository.save(new QuantityMeasurementEntity(foot, inches, i % 2 == 0 ? "ADD" : "SUBTRACT", foot));
        }
        assertEquals(1200, repository.getAllMeasurements().size());
        assertEquals(600, repository.getMeasurementsByOperation("ADD").size());
    }

    @Test
    void testData_SurvivesRestart(@TempDir Path folder) {
        String url = "jdbc:h2:" + folder.resolve("measurements").toString().replace('\\', '/');
        QuantityMeasurementDatabaseRepository first =
                new QuantityMeasurementDatabaseRepository(new ConnectionPool(url, "sa", "", 1, 1000));
        first.save(new QuantityMeasurementEntity(foot, inches, "ADD", foot));
        first.releaseResources();

        QuantityMeasurementDatabaseRepository second =
                new QuantityMeasurementDatabaseRepository(new ConnectionPool(url, "sa", "", 1, 1000));
        assertEquals(1, second.getTotalCount());
        second.releaseResources();
    }
}
