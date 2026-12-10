
package com.library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.stereotype.Repository;

import com.library.model.Book;

@Repository
public class BookDAO {

    // Spring-managed database connection pool
    private final DataSource dataSource;

    // Constructor injection
    public BookDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // Add a book to the database
    public void addBook(Book book) throws SQLException {

        String sql = "INSERT INTO books (isbn, title, author, year, available) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = dataSource.getConnection();

             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, book.getIsbn());
            statement.setString(2, book.getTitle());
            statement.setString(3, book.getAuthor());
            statement.setInt(4, book.getYear());
            statement.setBoolean(5, book.isAvailable());

            statement.executeUpdate();
        }
    }

    // Retrieve all books from the database
    public List<Book> getAllBooks() throws SQLException {

        List<Book> books = new ArrayList<>();

        String sql = "SELECT * FROM books";

        try (Connection connection = dataSource.getConnection();

             PreparedStatement statement = connection.prepareStatement(sql);

             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                Book book = new Book(
                        resultSet.getString("title"),
                        resultSet.getString("author"),
                        resultSet.getInt("year"),
                        resultSet.getString("isbn")
                );

                book.setAvailable(
                        resultSet.getBoolean("available")
                );

                books.add(book);
            }
        }

        return books;
    }

    // Retrieve a book using its ISBN
    public Book getBookByISBN(String isbn) throws SQLException {

        String sql = "SELECT * FROM books WHERE isbn = ?";

        try (Connection connection = dataSource.getConnection();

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

                    book.setAvailable(
                            resultSet.getBoolean("available")
                    );

                    return book;
                }
            }
        }

        return null;
    }

    // Remove a book using its ISBN
    public boolean removeBook(String isbn) throws SQLException {

        String sql = "DELETE FROM books WHERE isbn = ?";

        try (Connection connection = dataSource.getConnection();

             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, isbn);

            int rowsAffected = statement.executeUpdate();

            return rowsAffected > 0;
        }
    }
}
