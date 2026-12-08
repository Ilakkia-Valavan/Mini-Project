
package com.library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.library.database.DatabaseConnection;
import com.library.exception.BookNotAvailableException;
import com.library.exception.BookNotFoundException;
import com.library.exception.BorrowLimitExceededException;

public class BorrowDAO {


    // Borrow a book for a registered member
    public void borrowBook(String memberId, String isbn)
            throws SQLException, BorrowLimitExceededException {

        String checkMemberSQL =
                "SELECT member_id FROM members WHERE member_id = ? FOR UPDATE";

        String checkBookSQL =
                "SELECT available FROM books WHERE isbn = ? FOR UPDATE";

        String countBooksSQL =
                "SELECT COUNT(*) FROM borrowed_books WHERE member_id = ?";

        String insertBorrowSQL =
                "INSERT INTO borrowed_books (member_id, isbn) VALUES (?, ?)";

        String updateBookSQL =
                "UPDATE books SET available = FALSE WHERE isbn = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            // Start the transaction
            connection.setAutoCommit(false);

            try {

                // STEP 1: Check whether the member exists
                try (PreparedStatement statement =
                             connection.prepareStatement(checkMemberSQL)) {

                    statement.setString(1, memberId);

                    try (ResultSet resultSet = statement.executeQuery()) {

                        if (!resultSet.next()) {
                            throw new IllegalArgumentException(
                                    "Member with ID " + memberId + " does not exist."
                            );
                        }
                    }
                }

                // STEP 2: Check whether the book exists and is available
                try (PreparedStatement statement =
                             connection.prepareStatement(checkBookSQL)) {

                    statement.setString(1, isbn);

                    try (ResultSet resultSet = statement.executeQuery()) {

                        if (!resultSet.next()) {
                            throw new BookNotFoundException(
                                    "Book with ISBN " + isbn + " was not found."
                            );
                        }

                        boolean available = resultSet.getBoolean("available");

                        if (!available) {
                            throw new BookNotAvailableException(
                                    "This book is currently unavailable."
                            );
                        }
                    }
                }

                // STEP 3: Check how many books the member has borrowed
                try (PreparedStatement statement =
                             connection.prepareStatement(countBooksSQL)) {

                    statement.setString(1, memberId);

                    try (ResultSet resultSet = statement.executeQuery()) {

                        if (resultSet.next()) {

                            int borrowedCount = resultSet.getInt(1);

                            if (borrowedCount >= 3) {
                                throw new BorrowLimitExceededException(
                                        "You cannot borrow more than 3 books!"
                                );
                            }
                        }
                    }
                }

                // STEP 4: Insert the borrowing record
                try (PreparedStatement statement =
                             connection.prepareStatement(insertBorrowSQL)) {

                    statement.setString(1, memberId);
                    statement.setString(2, isbn);

                    statement.executeUpdate();
                }

                // STEP 5: Update the book's availability
                try (PreparedStatement statement =
                             connection.prepareStatement(updateBookSQL)) {

                    statement.setString(1, isbn);

                    statement.executeUpdate();
                }

                // STEP 6: Save all database changes
                connection.commit();

            } catch (SQLException | RuntimeException |
                     BorrowLimitExceededException e) {

                // Cancel all changes if anything goes wrong
                connection.rollback();

                throw e;
            }
        }
    }


    // Return a borrowed book
    public void returnBook(String memberId, String isbn)
            throws SQLException {

        String checkMemberSQL =
                "SELECT member_id FROM members WHERE member_id = ? FOR UPDATE";

        String checkBookSQL =
                "SELECT isbn FROM books WHERE isbn = ? FOR UPDATE";

        String checkBorrowSQL =
                "SELECT isbn FROM borrowed_books "
                + "WHERE member_id = ? AND isbn = ?";

        String deleteBorrowSQL =
                "DELETE FROM borrowed_books "
                + "WHERE member_id = ? AND isbn = ?";

        String updateBookSQL =
                "UPDATE books SET available = TRUE WHERE isbn = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            // Start the transaction
            connection.setAutoCommit(false);

            try {

                // STEP 1: Check whether the member exists
                try (PreparedStatement statement =
                             connection.prepareStatement(checkMemberSQL)) {

                    statement.setString(1, memberId);

                    try (ResultSet resultSet = statement.executeQuery()) {

                        if (!resultSet.next()) {
                            throw new IllegalArgumentException(
                                    "Member with ID " + memberId + " does not exist."
                            );
                        }
                    }
                }

                // STEP 2: Check whether the book exists
                try (PreparedStatement statement =
                             connection.prepareStatement(checkBookSQL)) {

                    statement.setString(1, isbn);

                    try (ResultSet resultSet = statement.executeQuery()) {

                        if (!resultSet.next()) {
                            throw new BookNotFoundException(
                                    "Book with ISBN " + isbn + " was not found."
                            );
                        }
                    }
                }

                // STEP 3: Check whether this member borrowed this book
                try (PreparedStatement statement =
                             connection.prepareStatement(checkBorrowSQL)) {

                    statement.setString(1, memberId);
                    statement.setString(2, isbn);

                    try (ResultSet resultSet = statement.executeQuery()) {

                        if (!resultSet.next()) {
                            throw new IllegalStateException(
                                    "This member has not borrowed this book."
                            );
                        }
                    }
                }

                // STEP 4: Delete the borrowing record
                try (PreparedStatement statement =
                             connection.prepareStatement(deleteBorrowSQL)) {

                    statement.setString(1, memberId);
                    statement.setString(2, isbn);

                    int rowsAffected = statement.executeUpdate();

                    if (rowsAffected != 1) {
                        throw new SQLException(
                                "Could not remove the borrowing record."
                        );
                    }
                }

                // STEP 5: Update the book's availability
                try (PreparedStatement statement =
                             connection.prepareStatement(updateBookSQL)) {

                    statement.setString(1, isbn);

                    int rowsAffected = statement.executeUpdate();

                    if (rowsAffected != 1) {
                        throw new SQLException(
                                "Could not update book availability."
                        );
                    }
                }

                // STEP 6: Save all database changes
                connection.commit();

            } catch (SQLException | RuntimeException e) {

                // Cancel all changes if anything goes wrong
                connection.rollback();

                throw e;
            }
        }
    }



}
