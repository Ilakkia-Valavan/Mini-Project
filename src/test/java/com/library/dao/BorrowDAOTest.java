
package com.library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.library.database.DatabaseConnection;
import com.library.exception.BookNotAvailableException;
import com.library.exception.BookNotFoundException;
import com.library.exception.BorrowLimitExceededException;
import com.library.model.Book;
import com.library.model.BorrowedBook;
import com.library.model.Member;

class BorrowDAOTest {

    private BorrowDAO borrowDAO;
    private BookDAO bookDAO;
    private MemberDAO memberDAO;

    private static final String MEMBER_1 = "TEST-BORROW-M001";
    private static final String MEMBER_2 = "TEST-BORROW-M002";

    private static final String ISBN_1 = "TEST-BORROW-ISBN-001";
    private static final String ISBN_2 = "TEST-BORROW-ISBN-002";
    private static final String ISBN_3 = "TEST-BORROW-ISBN-003";
    private static final String ISBN_4 = "TEST-BORROW-ISBN-004";

    @BeforeEach
    void setUp() throws SQLException {

        borrowDAO = new BorrowDAO();
        bookDAO = new BookDAO();
        memberDAO = new MemberDAO();

        cleanUpTestData();
    }

    @AfterEach
    void tearDown() throws SQLException {
        cleanUpTestData();
    }

    // Clean up only records created by these tests
    private void cleanUpTestData() throws SQLException {

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM borrowed_books "
                     + "WHERE member_id IN (?, ?) "
                     + "OR isbn IN (?, ?, ?, ?)")) {

            statement.setString(1, MEMBER_1);
            statement.setString(2, MEMBER_2);
            statement.setString(3, ISBN_1);
            statement.setString(4, ISBN_2);
            statement.setString(5, ISBN_3);
            statement.setString(6, ISBN_4);

            statement.executeUpdate();
        }

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM books WHERE isbn IN (?, ?, ?, ?)")) {

            statement.setString(1, ISBN_1);
            statement.setString(2, ISBN_2);
            statement.setString(3, ISBN_3);
            statement.setString(4, ISBN_4);

            statement.executeUpdate();
        }

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM members WHERE member_id IN (?, ?)")) {

            statement.setString(1, MEMBER_1);
            statement.setString(2, MEMBER_2);

            statement.executeUpdate();
        }
    }

    // Helper method to create a test member
    private void createMember(String memberId) throws SQLException {

        Member member = new Member(
                "Test Member",
                memberId,
                "test@example.com"
        );

        memberDAO.addMember(member);
    }

    // Helper method to create a test book
    private void createBook(String isbn) throws SQLException {

        Book book = new Book(
                "Test Java Book",
                "Test Author",
                2025,
                isbn
        );

        bookDAO.addBook(book);
    }

    // TEST 1: Successfully borrow an available book
    @Test
    void testBorrowBook() throws Exception {

        createMember(MEMBER_1);
        createBook(ISBN_1);

        borrowDAO.borrowBook(MEMBER_1, ISBN_1);

        Book borrowedBook = bookDAO.getBookByISBN(ISBN_1);

        assertNotNull(borrowedBook);
        assertFalse(borrowedBook.isAvailable());

        // Verify the borrowing record exists
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT * FROM borrowed_books "
                     + "WHERE member_id = ? AND isbn = ?")) {

            statement.setString(1, MEMBER_1);
            statement.setString(2, ISBN_1);

            try (ResultSet resultSet = statement.executeQuery()) {
                assertTrue(resultSet.next());
            }
        }
    }

    // TEST 2: Attempt to borrow a nonexistent book
    @Test
    void testBorrowBookWhenBookDoesNotExist() throws Exception {

        createMember(MEMBER_1);

        assertThrows(BookNotFoundException.class,
                () -> borrowDAO.borrowBook(MEMBER_1, "INVALID-ISBN"));
    }

    // TEST 3: Attempt to borrow an unavailable book
    @Test
    void testBorrowBookWhenBookIsUnavailable() throws Exception {

        createMember(MEMBER_1);
        createMember(MEMBER_2);
        createBook(ISBN_1);

        // First member borrows the book
        borrowDAO.borrowBook(MEMBER_1, ISBN_1);

        // Second member attempts to borrow the same book
        assertThrows(BookNotAvailableException.class,
                () -> borrowDAO.borrowBook(MEMBER_2, ISBN_1));
    }

    // TEST 4: Attempt to borrow using a nonexistent member
    @Test
    void testBorrowBookWhenMemberDoesNotExist() throws Exception {

        createBook(ISBN_1);

        assertThrows(IllegalArgumentException.class,
                () -> borrowDAO.borrowBook("INVALID-MEMBER", ISBN_1));
    }

    // TEST 5: Attempt to borrow more than three books
    @Test
    void testBorrowBookWhenMemberExceedsLimit() throws Exception {

        createMember(MEMBER_1);

        createBook(ISBN_1);
        createBook(ISBN_2);
        createBook(ISBN_3);
        createBook(ISBN_4);

        // Borrow the first three books
        borrowDAO.borrowBook(MEMBER_1, ISBN_1);
        borrowDAO.borrowBook(MEMBER_1, ISBN_2);
        borrowDAO.borrowBook(MEMBER_1, ISBN_3);

        // Attempt to borrow a fourth book
        assertThrows(BorrowLimitExceededException.class,
                () -> borrowDAO.borrowBook(MEMBER_1, ISBN_4));

        // The fourth book should remain available
        Book fourthBook = bookDAO.getBookByISBN(ISBN_4);

        assertNotNull(fourthBook);
        assertTrue(fourthBook.isAvailable());
    }

    // TEST 6: Verify book availability after borrowing
    @Test
    void testBookAvailabilityAfterBorrowing() throws Exception {

        createMember(MEMBER_1);
        createBook(ISBN_1);

        borrowDAO.borrowBook(MEMBER_1, ISBN_1);

        Book book = bookDAO.getBookByISBN(ISBN_1);

        assertNotNull(book);
        assertFalse(book.isAvailable());
    }


    @Test
    void testReturnBook() throws Exception {

        createMember(MEMBER_1);
        createBook(ISBN_1);

        // Borrow the book first
        borrowDAO.borrowBook(MEMBER_1, ISBN_1);

        // Return the book
        borrowDAO.returnBook(MEMBER_1, ISBN_1);

        // Verify that the book is available again
        Book returnedBook = bookDAO.getBookByISBN(ISBN_1);

        assertNotNull(returnedBook);
        assertTrue(returnedBook.isAvailable());

        // Verify that the borrowing record was deleted
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT * FROM borrowed_books "
                     + "WHERE member_id = ? AND isbn = ?")) {

            statement.setString(1, MEMBER_1);
            statement.setString(2, ISBN_1);

            try (ResultSet resultSet = statement.executeQuery()) {
                assertFalse(resultSet.next());
            }
        }
    }


    @Test
    void testReturnBookWhenBookWasNotBorrowed() throws Exception {

        createMember(MEMBER_1);
        createBook(ISBN_1);

        assertThrows(IllegalStateException.class,
                () -> borrowDAO.returnBook(MEMBER_1, ISBN_1));
    }


    @Test
    void testReturnBookWhenBookDoesNotExist() throws Exception {

        createMember(MEMBER_1);

        assertThrows(BookNotFoundException.class,
                () -> borrowDAO.returnBook(MEMBER_1, "INVALID-ISBN"));
    }


    @Test
    void testReturnBookWhenMemberDoesNotExist() throws Exception {

        assertThrows(IllegalArgumentException.class,
                () -> borrowDAO.returnBook("INVALID-MEMBER", ISBN_1));
    }


    @Test
    void testGetAllBorrowedBooks() throws Exception {

        // Create two members
        createMember(MEMBER_1);
        createMember(MEMBER_2);

        // Create two books
        createBook(ISBN_1);
        createBook(ISBN_2);

        // Each member borrows one book
        borrowDAO.borrowBook(MEMBER_1, ISBN_1);
        borrowDAO.borrowBook(MEMBER_2, ISBN_2);

        // Retrieve all borrowed books
        List<BorrowedBook> borrowedBooks =
                borrowDAO.getAllBorrowedBooks();

        // Verify that both records were retrieved
        assertEquals(2, borrowedBooks.size());
    }


    @Test
    void testGetAllBorrowedBooksContainsCorrectDetails() throws Exception {

        createMember(MEMBER_1);
        createBook(ISBN_1);

        borrowDAO.borrowBook(MEMBER_1, ISBN_1);

        List<BorrowedBook> borrowedBooks =
                borrowDAO.getAllBorrowedBooks();

        assertEquals(1, borrowedBooks.size());

        BorrowedBook borrowedBook = borrowedBooks.get(0);

        assertEquals(MEMBER_1, borrowedBook.getMemberId());
        assertEquals("Test Member", borrowedBook.getMemberName());
        assertEquals("test@example.com", borrowedBook.getMemberEmail());

        assertEquals(ISBN_1, borrowedBook.getIsbn());
        assertEquals("Test Java Book", borrowedBook.getTitle());
        assertEquals("Test Author", borrowedBook.getAuthor());
        assertEquals(2025, borrowedBook.getYear());

        assertNotNull(borrowedBook.getBorrowedAt());
    }


    @Test
    void testGetAllBorrowedBooksWhenNoneExist() throws Exception {

        List<BorrowedBook> borrowedBooks =
                borrowDAO.getAllBorrowedBooks();

        assertNotNull(borrowedBooks);
        assertTrue(borrowedBooks.isEmpty());
    }


    @Test
    void testReturnedBookIsExcludedFromAllBorrowedBooks() throws Exception {

        createMember(MEMBER_1);
        createBook(ISBN_1);
        createBook(ISBN_2);

        // Borrow both books
        borrowDAO.borrowBook(MEMBER_1, ISBN_1);
        borrowDAO.borrowBook(MEMBER_1, ISBN_2);

        // Return the first book
        borrowDAO.returnBook(MEMBER_1, ISBN_1);

        // Retrieve all currently borrowed books
        List<BorrowedBook> borrowedBooks =
                borrowDAO.getAllBorrowedBooks();

        // Only the second book should remain
        assertEquals(1, borrowedBooks.size());

        assertEquals(ISBN_2, borrowedBooks.get(0).getIsbn());
        assertEquals("Test Java Book", borrowedBooks.get(0).getTitle());
    }


    @Test
    void testGetBorrowedBookCount() throws Exception {

        createMember(MEMBER_1);

        createBook(ISBN_1);
        createBook(ISBN_2);

        // Member borrows two books
        borrowDAO.borrowBook(MEMBER_1, ISBN_1);
        borrowDAO.borrowBook(MEMBER_1, ISBN_2);

        // Retrieve the borrowing count
        int borrowedCount =
                borrowDAO.getBorrowedBookCount(MEMBER_1);

        assertEquals(2, borrowedCount);
    }


    @Test
    void testGetBorrowedBookCountWhenOneBookIsBorrowed()
            throws Exception {

        createMember(MEMBER_1);
        createBook(ISBN_1);

        borrowDAO.borrowBook(MEMBER_1, ISBN_1);

        int borrowedCount =
                borrowDAO.getBorrowedBookCount(MEMBER_1);

        assertEquals(1, borrowedCount);
    }


    @Test
    void testGetBorrowedBookCountWhenNoBooksAreBorrowed()
            throws Exception {

        createMember(MEMBER_1);

        int borrowedCount =
                borrowDAO.getBorrowedBookCount(MEMBER_1);

        assertEquals(0, borrowedCount);
    }


    @Test
    void testGetBorrowedBookCountAfterReturningBook()
            throws Exception {

        createMember(MEMBER_1);

        createBook(ISBN_1);
        createBook(ISBN_2);

        // Borrow two books
        borrowDAO.borrowBook(MEMBER_1, ISBN_1);
        borrowDAO.borrowBook(MEMBER_1, ISBN_2);

        // Verify initial count
        assertEquals(2,
                borrowDAO.getBorrowedBookCount(MEMBER_1));

        // Return one book
        borrowDAO.returnBook(MEMBER_1, ISBN_1);

        // Verify updated count
        assertEquals(1,
                borrowDAO.getBorrowedBookCount(MEMBER_1));
    }












}
