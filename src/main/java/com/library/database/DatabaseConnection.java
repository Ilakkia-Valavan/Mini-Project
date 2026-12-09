
package com.library.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // PostgreSQL database connection details
    //local database
    private static final String URL =
            "jdbc:postgresql://localhost:5432/library_db";

    private static final String USERNAME = "postgres";

    // Read the password from a Windows environment variable
    private static final String PASSWORD =
            System.getenv("DB_PASSWORD");

    // Establish a connection to PostgreSQL
    public static Connection getConnection() throws SQLException {

        if (PASSWORD == null || PASSWORD.isBlank()) {
            throw new IllegalStateException(
                    "DB_PASSWORD environment variable is not set!"
            );
        }

        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}
