
package com.library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.stereotype.Repository;

@Repository
public class ReportDAO {

    private final DataSource dataSource;

    // Constructor injection
    public ReportDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // Retrieve the library summary from the database
    public Map<String, Integer> getLibrarySummary() throws SQLException {

        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM books) AS total_books, "

                + "(SELECT COUNT(*) FROM books "
                + "WHERE available = TRUE) AS available_books, "

                + "(SELECT COUNT(*) FROM books "
                + "WHERE available = FALSE) AS borrowed_books, "

                + "(SELECT COUNT(*) FROM members) AS total_members, "

                + "(SELECT COUNT(DISTINCT member_id) "
                + "FROM borrowed_books) AS members_with_borrowed_books, "

                + "(SELECT COUNT(*) "
                + "FROM members m "
                + "WHERE NOT EXISTS ("
                + "    SELECT 1 "
                + "    FROM borrowed_books bb "
                + "    WHERE bb.member_id = m.member_id"
                + ")) AS members_without_borrowed_books";

        Map<String, Integer> report = new HashMap<>();

        try (
                Connection connection = dataSource.getConnection();

                PreparedStatement statement = connection.prepareStatement(sql);

                ResultSet resultSet = statement.executeQuery()
        ) {

            if (resultSet.next()) {

                report.put(
                        "total_books",
                        resultSet.getInt("total_books")
                );

                report.put(
                        "available_books",
                        resultSet.getInt("available_books")
                );

                report.put(
                        "borrowed_books",
                        resultSet.getInt("borrowed_books")
                );

                report.put(
                        "total_members",
                        resultSet.getInt("total_members")
                );

                report.put(
                        "members_with_borrowed_books",
                        resultSet.getInt("members_with_borrowed_books")
                );

                report.put(
                        "members_without_borrowed_books",
                        resultSet.getInt("members_without_borrowed_books")
                );
            }
        }

        return report;
    }
}
