
package com.library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import javax.sql.DataSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.library.model.Book;

@SpringBootTest
class BookDAOTest {

    @Autowired
    private BookDAO bookDAO;

    @Autowired
    private DataSource dataSource;

    private static final String TEST_ISBN_1 = "9780134685991";
    private static final String TEST_ISBN_2 = "9780596009205";

    @BeforeEach
    void setUp() throws SQLException {

        // Remove only the test records, not the entire library database
        String deleteBorrowedBooksSQL =
                "DELETE FROM borrowed_books WHERE isbn IN (?, ?)";

        String deleteBooksSQL =
                "DELETE FROM books WHERE isbn IN (?, ?)";

        try (Connection connection = dataSource.getConnection()) {

            try (PreparedStatement statement =
                         connection.prepareStatement(deleteBorrowedBooksSQL)) {

                statement.setString(1, TEST_ISBN_1);
                statement.setString(2, TEST_ISBN_2);

                statement.executeUpdate();
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(deleteBooksSQL)) {

                statement.setString(1, TEST_ISBN_1);
                statement.setString(2, TEST_ISBN_2);

                statement.executeUpdate();
            }
        }
    }

    @Test
    void testAddBook() throws SQLException {

        Book book = new Book(
                "Effective Java",
                "Joshua Bloch",
                2018,
                TEST_ISBN_1
        );

        bookDAO.addBook(book);

        String sql = "SELECT * FROM books WHERE isbn = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, TEST_ISBN_1);

            try (var resultSet = statement.executeQuery()) {

                assertTrue(resultSet.next());

                assertEquals(
                        "Effective Java",
                        resultSet.getString("title")
                );
            }
        }
    }

    @Test
    void testGetAllBooks() throws SQLException {

        // Insert two test books
        Book book1 = new Book(
                "Effective Java",
                "Joshua Bloch",
                2018,
                TEST_ISBN_1
        );

        Book book2 = new Book(
                "Head First Java",
                "Kathy Sierra",
                2005,
                TEST_ISBN_2
        );

        bookDAO.addBook(book1);
        bookDAO.addBook(book2);

        // Retrieve all books
        List<Book> books = bookDAO.getAllBooks();

        // Verify the results
        assertEquals(2, books.size());

        assertTrue(
                books.stream().anyMatch(
                        book -> book.getTitle().equals("Effective Java")
                )
        );

        assertTrue(
                books.stream().anyMatch(
                        book -> book.getTitle().equals("Head First Java")
                )
        );
    }

    @Test
    void testGetBookByISBN() throws SQLException {

        Book book = new Book(
                "Effective Java",
                "Joshua Bloch",
                2018,
                TEST_ISBN_1
        );

        bookDAO.addBook(book);

        Book retrievedBook = bookDAO.getBookByISBN(TEST_ISBN_1);

        assertNotNull(retrievedBook);
        assertEquals("Effective Java", retrievedBook.getTitle());
        assertEquals("Joshua Bloch", retrievedBook.getAuthor());
        assertEquals(2018, retrievedBook.getYear());
        assertEquals(TEST_ISBN_1, retrievedBook.getIsbn());
        assertTrue(retrievedBook.isAvailable());
    }

    @Test
    void testGetBookByISBNWhenBookDoesNotExist() throws SQLException {

        Book retrievedBook = bookDAO.getBookByISBN("INVALID-ISBN");

        assertNull(retrievedBook);
    }

    @Test
    void testRemoveBook() throws SQLException {

        Book book = new Book(
                "Effective Java",
                "Joshua Bloch",
                2018,
                TEST_ISBN_1
        );

        bookDAO.addBook(book);

        boolean result = bookDAO.removeBook(TEST_ISBN_1);

        assertTrue(result);

        Book retrievedBook = bookDAO.getBookByISBN(TEST_ISBN_1);

        assertNull(retrievedBook);
    }

    @Test
    void testRemoveBookWhenBookDoesNotExist() throws SQLException {

        boolean result = bookDAO.removeBook("INVALID-ISBN");

        assertFalse(result);
    }
}
