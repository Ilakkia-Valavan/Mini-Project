//BookDAO.java
package com.library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.library.database.DatabaseConnection;
import com.library.model.Book;

public class BookDAO {

    // Add a book to the database
    public void addBook(Book book) throws SQLException {

        String sql = "INSERT INTO books (isbn, title, author, year, available) "
        + "VALUES (?, ?, ?, ?, ?)";
        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            // Set the values for each placeholder
            statement.setString(1, book.getIsbn());
            statement.setString(2, book.getTitle());
            statement.setString(3, book.getAuthor());
            statement.setInt(4, book.getYear());
            statement.setBoolean(5, book.isAvailable());

            // Execute the INSERT statement
            statement.executeUpdate();

        }
    }


    // Retrieve all books from the database
    public List<Book> getAllBooks() throws SQLException {

        List<Book> books = new ArrayList<>();

        String sql = "SELECT * FROM books";

        try (Connection connection =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql);

            ResultSet resultSet = statement.executeQuery()) {

            // Process each database record
            while (resultSet.next()) {

                // Create a Book object from the database record
                Book book = new Book(
                        resultSet.getString("title"),
                        resultSet.getString("author"),
                        resultSet.getInt("year"),
                        resultSet.getString("isbn")
                );

                // Restore the availability status
                book.setAvailable(
                        resultSet.getBoolean("available")
                );

                // Add the book to our Java list
                books.add(book);
            }
        }

        return books;
    }

    public Book getBookByISBN(String isbn) throws SQLException {

        String sql = "SELECT * FROM books WHERE isbn = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, isbn);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    Book book = new Book(
                            resultSet.getString("title"),
                            resultSet.getString("author"),
                            resultSet.getInt("year"),
                            resultSet.getString("isbn")
                    );

                    book.setAvailable(resultSet.getBoolean("available"));

                    return book;
                }
            }
        }

        return null;
    }

    public boolean removeBook(String isbn) throws SQLException {

        String sql = "DELETE FROM books WHERE isbn = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, isbn);

            int rowsAffected = statement.executeUpdate();

            return rowsAffected > 0;
        }
    }

}
