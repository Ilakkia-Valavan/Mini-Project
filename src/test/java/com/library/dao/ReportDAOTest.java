
package com.library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.library.database.DatabaseConnection;

public class ReportDAOTest {

    private ReportDAO reportDAO;

    private static final String TEST_MEMBER_1 =
            "TEST-REPORT-M001";

    private static final String TEST_MEMBER_2 =
            "TEST-REPORT-M002";

    private static final String TEST_ISBN_1 =
            "TEST-REPORT-ISBN-001";

    private static final String TEST_ISBN_2 =
            "TEST-REPORT-ISBN-002";

    @BeforeEach
    void setUp() throws SQLException {

        reportDAO = new ReportDAO();

        cleanUpTestData();
    }

    @AfterEach
    void tearDown() throws SQLException {

        cleanUpTestData();
    }

    private void cleanUpTestData() throws SQLException {

        try (
            Connection connection =
                    DatabaseConnection.getConnection()
        ) {

            String deleteBorrowedBooks =
                    "DELETE FROM borrowed_books "
                    + "WHERE member_id IN (?, ?) "
                    + "OR isbn IN (?, ?)";

            try (
                PreparedStatement statement =
                        connection.prepareStatement(
                                deleteBorrowedBooks
                        )
            ) {

                statement.setString(1, TEST_MEMBER_1);
                statement.setString(2, TEST_MEMBER_2);
                statement.setString(3, TEST_ISBN_1);
                statement.setString(4, TEST_ISBN_2);

                statement.executeUpdate();
            }

            String deleteBooks =
                    "DELETE FROM books "
                    + "WHERE isbn IN (?, ?)";

            try (
                PreparedStatement statement =
                        connection.prepareStatement(deleteBooks)
            ) {

                statement.setString(1, TEST_ISBN_1);
                statement.setString(2, TEST_ISBN_2);

                statement.executeUpdate();
            }

            String deleteMembers =
                    "DELETE FROM members "
                    + "WHERE member_id IN (?, ?)";

            try (
                PreparedStatement statement =
                        connection.prepareStatement(deleteMembers)
            ) {

                statement.setString(1, TEST_MEMBER_1);
                statement.setString(2, TEST_MEMBER_2);

                statement.executeUpdate();
            }
        }
    }

    private void insertTestData() throws SQLException {

        try (
            Connection connection =
                    DatabaseConnection.getConnection()
        ) {

            // Insert an available book.

            String insertAvailableBook =
                    "INSERT INTO books "
                    + "(isbn, title, author, year, available) "
                    + "VALUES (?, ?, ?, ?, ?)";

            try (
                PreparedStatement statement =
                        connection.prepareStatement(
                                insertAvailableBook
                        )
            ) {

                statement.setString(1, TEST_ISBN_1);
                statement.setString(2, "Test Available Book");
                statement.setString(3, "Test Author");
                statement.setInt(4, 2024);
                statement.setBoolean(5, true);

                statement.executeUpdate();
            }

            // Insert a borrowed book.

            try (
                PreparedStatement statement =
                        connection.prepareStatement(
                                insertAvailableBook
                        )
            ) {

                statement.setString(1, TEST_ISBN_2);
                statement.setString(2, "Test Borrowed Book");
                statement.setString(3, "Test Author");
                statement.setInt(4, 2024);
                statement.setBoolean(5, false);

                statement.executeUpdate();
            }

            // Insert the first member.

            String insertMember =
                    "INSERT INTO members "
                    + "(member_id, name, email) "
                    + "VALUES (?, ?, ?)";

            try (
                PreparedStatement statement =
                        connection.prepareStatement(insertMember)
            ) {

                statement.setString(1, TEST_MEMBER_1);
                statement.setString(2, "Report Test Member 1");
                statement.setString(
                        3,
                        "reporttest1@example.com"
                );

                statement.executeUpdate();
            }

            // Insert the second member.

            try (
                PreparedStatement statement =
                        connection.prepareStatement(insertMember)
            ) {

                statement.setString(1, TEST_MEMBER_2);
                statement.setString(2, "Report Test Member 2");
                statement.setString(
                        3,
                        "reporttest2@example.com"
                );

                statement.executeUpdate();
            }

            // Insert one borrowing record.

            String insertBorrowedBook =
                    "INSERT INTO borrowed_books "
                    + "(member_id, isbn) "
                    + "VALUES (?, ?)";

            try (
                PreparedStatement statement =
                        connection.prepareStatement(
                                insertBorrowedBook
                        )
            ) {

                statement.setString(1, TEST_MEMBER_1);
                statement.setString(2, TEST_ISBN_2);

                statement.executeUpdate();
            }
        }
    }

    @Test
    void testGetLibrarySummaryReturnsAllStatistics()
            throws SQLException {

        Map<String, Integer> report =
                reportDAO.getLibrarySummary();

        assertNotNull(report);

        assertTrue(report.containsKey("total_books"));
        assertTrue(report.containsKey("available_books"));
        assertTrue(report.containsKey("borrowed_books"));

        assertTrue(report.containsKey("total_members"));

        assertTrue(
                report.containsKey(
                        "members_with_borrowed_books"
                )
        );

        assertTrue(
                report.containsKey(
                        "members_without_borrowed_books"
                )
        );
    }

    @Test
    void testGetLibrarySummaryBookCounts()
            throws SQLException {

        Map<String, Integer> before =
                reportDAO.getLibrarySummary();

        insertTestData();

        Map<String, Integer> after =
                reportDAO.getLibrarySummary();

        assertEquals(
                before.get("total_books") + 2,
                after.get("total_books")
        );

        assertEquals(
                before.get("available_books") + 1,
                after.get("available_books")
        );

        assertEquals(
                before.get("borrowed_books") + 1,
                after.get("borrowed_books")
        );
    }

    @Test
    void testGetLibrarySummaryMemberCounts()
            throws SQLException {

        Map<String, Integer> before =
                reportDAO.getLibrarySummary();

        insertTestData();

        Map<String, Integer> after =
                reportDAO.getLibrarySummary();

        assertEquals(
                before.get("total_members") + 2,
                after.get("total_members")
        );

        assertEquals(
                before.get("members_with_borrowed_books") + 1,
                after.get("members_with_borrowed_books")
        );

        assertEquals(
                before.get("members_without_borrowed_books") + 1,
                after.get("members_without_borrowed_books")
        );
    }

    @Test
    void testGetLibrarySummaryConsistency()
            throws SQLException {

        Map<String, Integer> report =
                reportDAO.getLibrarySummary();

        assertEquals(
                report.get("total_books"),
                report.get("available_books")
                        + report.get("borrowed_books")
        );

        assertEquals(
                report.get("total_members"),
                report.get("members_with_borrowed_books")
                        + report.get("members_without_borrowed_books")
        );
    }
}
