
package com.library.database;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;

class DatabaseConnectionTest {

    @Test
    void testDatabaseConnection() throws SQLException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            assertNotNull(connection);
            assertFalse(connection.isClosed());

            System.out.println(
                    "Successfully connected to PostgreSQL!"
            );

            System.out.println(
                    "Database: " +
                    connection.getCatalog()
            );
        }
    }
}
