package com.app.quantitymeasurement.repository;

import com.app.quantitymeasurement.entity.QuantityMeasurementEntity;
import com.app.quantitymeasurement.exception.DatabaseException;
import com.app.quantitymeasurement.util.ConnectionPool;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Keeps the history in a relational database with plain JDBC.
// Values are always given to the SQL through ? placeholders, so they can never run as SQL.
public class QuantityMeasurementDatabaseRepository implements IQuantityMeasurementRepository {

    private static final Logger logger = LoggerFactory.getLogger(QuantityMeasurementDatabaseRepository.class);

    private static final String INSERT_ENTITY = """
            INSERT INTO quantity_measurement_entity
                (this_value, this_unit, this_measurement_type,
                 that_value, that_unit, that_measurement_type, operation,
                 result_value, result_unit, result_measurement_type, result_string,
                 is_error, error_message, created_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""";
    private static final String INSERT_HISTORY = """
            INSERT INTO quantity_measurement_history (entity_id, operation, status, recorded_at)
            VALUES (?, ?, ?, ?)""";
    private static final String SELECT = "SELECT * FROM quantity_measurement_entity";
    private static final String ORDER = " ORDER BY id";

    // a piece of database work that uses one connection
    @FunctionalInterface
    private interface DatabaseWork<R> {

        R run(Connection connection) throws SQLException;
    }

    private final ConnectionPool pool;

    public QuantityMeasurementDatabaseRepository(ConnectionPool pool) {
        this.pool = pool;
        createTables();
        logger.info("Database repository ready");
    }

    // The measurement and its history row are saved together. If one fails, neither is kept.
    @Override
    public void save(QuantityMeasurementEntity entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity cannot be null");
        }
        withConnection("Could not save the measurement", connection -> {
            connection.setAutoCommit(false);
            try {
                long id = insertEntity(connection, entity);
                insertHistory(connection, id, entity);
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
            return null;
        });
    }

    @Override
    public List<QuantityMeasurementEntity> getAllMeasurements() {
        return find(SELECT + ORDER);
    }

    @Override
    public List<QuantityMeasurementEntity> getMeasurementsByOperation(String operation) {
        return find(SELECT + " WHERE operation = ?" + ORDER, operation);
    }

    @Override
    public List<QuantityMeasurementEntity> getMeasurementsByType(String measurementType) {
        return find(SELECT + " WHERE this_measurement_type = ?" + ORDER, measurementType);
    }

    @Override
    public int getTotalCount() {
        return withConnection("Could not count the measurements", connection -> {
            try (PreparedStatement statement =
                            connection.prepareStatement("SELECT COUNT(*) FROM quantity_measurement_entity");
                    ResultSet rows = statement.executeQuery()) {
                rows.next();
                return rows.getInt(1);
            }
        });
    }

    // the history rows are deleted with them, see ON DELETE CASCADE in schema.sql
    @Override
    public void deleteAll() {
        int deleted = withConnection("Could not delete the measurements", connection -> {
            try (PreparedStatement statement =
                    connection.prepareStatement("DELETE FROM quantity_measurement_entity")) {
                return statement.executeUpdate();
            }
        });
        logger.info("Deleted {} measurements", deleted);
    }

    @Override
    public String getPoolStatistics() {
        return pool.getStatistics();
    }

    @Override
    public void releaseResources() {
        pool.closeAll();
    }

    // borrows a connection, does the work and always gives the connection back
    private <R> R withConnection(String problem, DatabaseWork<R> work) {
        Connection connection = pool.acquire();
        try {
            return work.run(connection);
        } catch (SQLException e) {
            throw new DatabaseException(problem + ": " + e.getMessage(), e);
        } finally {
            pool.release(connection);
        }
    }

    private static long insertEntity(Connection connection, QuantityMeasurementEntity entity) throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(INSERT_ENTITY, Statement.RETURN_GENERATED_KEYS)) {
            // same order as the columns in INSERT_ENTITY
            setValues(statement,
                    entity.getThisValue(), entity.getThisUnit(), entity.getThisMeasurementType(),
                    entity.getThatValue(), entity.getThatUnit(), entity.getThatMeasurementType(),
                    entity.getOperation(),
                    entity.getResultValue(), entity.getResultUnit(), entity.getResultMeasurementType(),
                    entity.getResultString(),
                    entity.isError(), entity.getErrorMessage(), entity.getCreatedAt());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getLong(1);
            }
        }
    }

    private static void insertHistory(Connection connection, long id, QuantityMeasurementEntity entity)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_HISTORY)) {
            setValues(statement, id, entity.getOperation(),
                    entity.isError() ? "FAILED" : "SUCCESS", entity.getCreatedAt());
            statement.executeUpdate();
        }
    }

    private List<QuantityMeasurementEntity> find(String sql, Object... values) {
        return withConnection("Could not read the measurements", connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                setValues(statement, values);
                List<QuantityMeasurementEntity> found = new ArrayList<>();
                try (ResultSet rows = statement.executeQuery()) {
                    while (rows.next()) {
                        found.add(toEntity(rows));
                    }
                }
                return found;
            }
        });
    }

    private static void setValues(PreparedStatement statement, Object... values) throws SQLException {
        for (int i = 0; i < values.length; i++) {
            statement.setObject(i + 1, values[i]);
        }
    }

    private static QuantityMeasurementEntity toEntity(ResultSet row) throws SQLException {
        return new QuantityMeasurementEntity(
                row.getObject("this_value", Double.class),
                row.getString("this_unit"),
                row.getString("this_measurement_type"),
                row.getObject("that_value", Double.class),
                row.getString("that_unit"),
                row.getString("that_measurement_type"),
                row.getString("operation"),
                row.getObject("result_value", Double.class),
                row.getString("result_unit"),
                row.getString("result_measurement_type"),
                row.getString("result_string"),
                row.getBoolean("is_error"),
                row.getString("error_message"),
                row.getObject("created_at", LocalDateTime.class));
    }

    private void createTables() {
        String schema = readSchema();
        withConnection("Could not create the tables", connection -> {
            try (Statement statement = connection.createStatement()) {
                for (String sql : schema.split(";")) {
                    if (!sql.isBlank()) {
                        statement.execute(sql);
                    }
                }
            }
            return null;
        });
    }

    private static String readSchema() {
        try (InputStream in = QuantityMeasurementDatabaseRepository.class.getResourceAsStream("/db/schema.sql")) {
            if (in == null) {
                throw new DatabaseException("db/schema.sql is missing");
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DatabaseException("Could not read db/schema.sql", e);
        }
    }
}
