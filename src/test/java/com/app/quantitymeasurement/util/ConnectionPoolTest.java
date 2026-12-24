package com.app.quantitymeasurement.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.app.quantitymeasurement.exception.DatabaseException;
import java.sql.Connection;
import java.sql.SQLException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class ConnectionPoolTest {

    // two connections, and only a short wait when both are in use
    private final ConnectionPool pool = new ConnectionPool("jdbc:h2:mem:pool_test", "sa", "", 2, 50);

    @AfterEach
    void closePool() {
        pool.closeAll();
    }

    @Test
    void testConnectionPool_Initialization() {
        assertEquals("active=0, idle=2, size=2", pool.getStatistics());
    }

    @Test
    void testConnectionPool_Acquire_Release() {
        Connection connection = pool.acquire();
        assertEquals("active=1, idle=1, size=2", pool.getStatistics());
        pool.release(connection);
        assertEquals("active=0, idle=2, size=2", pool.getStatistics());
    }

    @Test
    void testConnectionPool_AllConnectionsExhausted() {
        Connection first = pool.acquire();
        pool.acquire();
        assertThrows(DatabaseException.class, pool::acquire);
        pool.release(first);
        assertEquals(first, pool.acquire());
    }

    @Test
    void testConnectionPool_ReleaseTwice_CountsOnce() {
        Connection connection = pool.acquire();
        pool.release(connection);
        pool.release(connection);
        assertEquals("active=0, idle=2, size=2", pool.getStatistics());
    }

    @Test
    void testConnectionPool_ReplacesBrokenConnection() throws SQLException {
        Connection first = pool.acquire();
        Connection second = pool.acquire();
        first.close();
        pool.release(first);
        assertTrue(pool.acquire().isValid(1));
        pool.release(second);
    }

    @Test
    void testConnectionPool_CloseAll() throws SQLException {
        Connection borrowed = pool.acquire();
        pool.closeAll();
        assertTrue(borrowed.isClosed());
        assertThrows(DatabaseException.class, pool::acquire);
        assertEquals("active=0, idle=0, size=2", pool.getStatistics());
    }

    @Test
    void testConnectionPool_CannotConnect() {
        DatabaseException error = assertThrows(DatabaseException.class,
                () -> new ConnectionPool("jdbc:nosuchdatabase:x", "sa", "", 1, 50));
        assertFalse(error.getMessage().isBlank());
    }
}
