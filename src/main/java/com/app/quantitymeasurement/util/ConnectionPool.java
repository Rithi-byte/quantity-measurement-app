package com.app.quantitymeasurement.util;

import com.app.quantitymeasurement.exception.DatabaseException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Opens a fixed number of connections once and lends them out, because opening one each time is slow.
public class ConnectionPool {

    private static final Logger logger = LoggerFactory.getLogger(ConnectionPool.class);

    private final String url;
    private final String username;
    private final String password;
    private final int size;
    private final int timeoutMillis;

    private final BlockingQueue<Connection> idle = new LinkedBlockingQueue<>();
    private final Set<Connection> active = ConcurrentHashMap.newKeySet();
    private volatile boolean closed;

    public ConnectionPool(ApplicationConfig config) {
        this(config.getDbUrl(), config.getDbUsername(), config.getDbPassword(),
                config.getPoolSize(), config.getPoolTimeoutMillis());
    }

    public ConnectionPool(String url, String username, String password, int size, int timeoutMillis) {
        if (size < 1) {
            throw new IllegalArgumentException("Pool size must be at least 1");
        }
        this.url = url;
        this.username = username;
        this.password = password;
        this.size = size;
        this.timeoutMillis = timeoutMillis;
        try {
            for (int i = 0; i < size; i++) {
                idle.add(open());
            }
        } catch (DatabaseException e) {
            closeAll();
            throw e;
        }
        logger.info("Connection pool ready with {} connections", size);
    }

    // waits for a free connection, and gives up after the timeout
    public Connection acquire() {
        if (closed) {
            throw new DatabaseException("Connection pool is closed");
        }
        Connection connection;
        try {
            connection = idle.poll(timeoutMillis, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new DatabaseException("Interrupted while waiting for a connection", e);
        }
        if (connection == null) {
            throw new DatabaseException("No free connection, all " + size + " are in use");
        }
        connection = replaceIfBroken(connection);
        active.add(connection);
        return connection;
    }

    // a connection that is not on loan is ignored, so giving one back twice does no harm
    public void release(Connection connection) {
        if (connection == null || !active.remove(connection)) {
            return;
        }
        if (closed) {
            close(connection);
        } else {
            idle.add(connection);
        }
    }

    public void closeAll() {
        closed = true;
        Connection connection;
        while ((connection = idle.poll()) != null) {
            close(connection);
        }
        for (Connection borrowed : active) {
            close(borrowed);
        }
        active.clear();
        logger.info("Connection pool closed");
    }

    public String getStatistics() {
        return "active=" + active.size() + ", idle=" + idle.size() + ", size=" + size;
    }

    private Connection open() {
        try {
            return DriverManager.getConnection(url, username, password);
        } catch (SQLException e) {
            throw new DatabaseException("Could not connect to " + url, e);
        }
    }

    // the database may have been restarted while the connection was waiting
    private Connection replaceIfBroken(Connection connection) {
        try {
            if (connection.isValid(1)) {
                return connection;
            }
        } catch (SQLException e) {
            logger.warn("Connection check failed: {}", e.getMessage());
        }
        close(connection);
        try {
            return open();
        } catch (DatabaseException e) {
            // keep the broken one in the pool, so its place is not lost and the next caller tries again
            idle.add(connection);
            throw e;
        }
    }

    private static void close(Connection connection) {
        try {
            connection.close();
        } catch (SQLException e) {
            logger.warn("Could not close a connection: {}", e.getMessage());
        }
    }
}
