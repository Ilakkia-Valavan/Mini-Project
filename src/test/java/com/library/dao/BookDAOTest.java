
package com.library.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.library.database.DatabaseConnection;
import com.library.model.Book;

class BookDAOTest {

    private BookDAO bookDAO;

    @BeforeEach
    void setUp() throws SQLException {

        bookDAO = new BookDAO();

        // Clear the test table before each test
        try (Connection connection =
                     DatabaseConnection.getConnection();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate(
                    "DELETE FROM borrowed_books"
            );

            statement.executeUpdate(
                    "DELETE FROM books"
            );
        }
    }

    @Test
    void testAddBook() throws SQLException {

        Book book = new Book(
                "Effective Java",
                "Joshua Bloch",
                2018,
                "9780134685991"
        );

        bookDAO.addBook(book);

        try (Connection connection =
                    DatabaseConnection.getConnection();
            Statement statement = connection.createStatement();
           ResultSet resultSet = statement.executeQuery(
        "SELECT * FROM books WHERE isbn = '9780134685991'"
            )) {

            assertTrue(resultSet.next());

            assertEquals(
                    "Effective Java",
                    resultSet.getString("title")
            );
        }
    }


    @Test
    void testGetAllBooks() throws SQLException {

        // Insert two test books
        Book book1 = new Book(
                "Effective Java",
                "Joshua Bloch",
                2018,
                "9780134685991"
        );

        Book book2 = new Book(
                "Head First Java",
                "Kathy Sierra",
                2005,
                "9780596009205"
        );

        bookDAO.addBook(book1);
        bookDAO.addBook(book2);

        // Retrieve all books
        List<Book> books = bookDAO.getAllBooks();

        // Verify the results
        assertEquals(2, books.size());

        assertEquals(
                "Effective Java",
                books.get(0).getTitle()
        );

        assertEquals(
                "Head First Java",
                books.get(1).getTitle()
        );

        
    }

    @Test
    void testGetBookByISBN() throws SQLException {

        Book book = new Book(
                "Effective Java",
                "Joshua Bloch",
                2018,
                "9780134685991"
        );

        bookDAO.addBook(book);

        Book retrievedBook = bookDAO.getBookByISBN("9780134685991");

        assertNotNull(retrievedBook);
        assertEquals("Effective Java", retrievedBook.getTitle());
        assertEquals("Joshua Bloch", retrievedBook.getAuthor());
        assertEquals(2018, retrievedBook.getYear());
        assertEquals("9780134685991", retrievedBook.getIsbn());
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
                "9780134685991"
        );

        bookDAO.addBook(book);

        boolean result = bookDAO.removeBook("9780134685991");

        assertTrue(result);

        Book retrievedBook = bookDAO.getBookByISBN("9780134685991");

        assertNull(retrievedBook);
    }

    @Test
    void testRemoveBookWhenBookDoesNotExist() throws SQLException {

        boolean result = bookDAO.removeBook("INVALID-ISBN");

        assertFalse(result);
    }

}
