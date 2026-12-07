
package com.library.service;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.library.exception.BookNotAvailableException;
import com.library.exception.BookNotFoundException;
import com.library.exception.BorrowLimitExceededException;
import com.library.model.Book;
import com.library.model.Member;

class LibraryServiceTest {

    private LibraryService libraryService;

    @BeforeEach
    void setUp() {
        libraryService = new LibraryService();
    }

    // Helper method to create and add a book
    private void addBook(String title, String author, int year, String isbn) {
        Book book = new Book(title, author, year, isbn);
        libraryService.addBook(book);
    }

    // Helper method to register a member
    private void registerMember(String name, String memberId) {
        Member member = new Member(
                name,
                memberId,
                name.toLowerCase().replace(" ", "") + "@example.com"
        );

        libraryService.registerMember(member);
    }

    // 1. Test adding a book
    @Test
    void testAddBook() {
        addBook("Effective Java", "Joshua Bloch", 2018, "1001");

        List<Book> books = libraryService.listBooks();

        assertEquals(1, books.size());
        assertEquals("Effective Java", books.get(0).getTitle());
    }

    // 2. Test adding a book with duplicate ISBN
    @Test
    void testAddBookWithDuplicateISBN() {
        addBook("Effective Java", "Joshua Bloch", 2018, "1001");

        assertThrows(IllegalArgumentException.class, () -> {
            addBook("Clean Code", "Robert Martin", 2008, "1001");
        });
    }

    // 3. Test adding a book with empty title
    @Test
    void testAddBookWithEmptyTitle() {
        assertThrows(IllegalArgumentException.class, () -> {
            addBook("", "Joshua Bloch", 2018, "1001");
        });
    }

    // 4. Test adding a book with empty author
    @Test
    void testAddBookWithEmptyAuthor() {
        assertThrows(IllegalArgumentException.class, () -> {
            addBook("Effective Java", "", 2018, "1001");
        });
    }

    // 5. Test adding a book with invalid year
    @Test
    void testAddBookWithInvalidYear() {
        assertThrows(IllegalArgumentException.class, () -> {
            addBook("Effective Java", "Joshua Bloch", 0, "1001");
        });
    }

    // 6. Test adding a book with empty ISBN
    @Test
    void testAddBookWithEmptyISBN() {
        assertThrows(IllegalArgumentException.class, () -> {
            addBook("Effective Java", "Joshua Bloch", 2018, "");
        });
    }

    // 7. Test listing all books
    @Test
    void testListBooks() {
        addBook("Effective Java", "Joshua Bloch", 2018, "1001");
        addBook("Clean Code", "Robert Martin", 2008, "1002");

        assertEquals(2, libraryService.listBooks().size());
    }

    // 8. Test listing books when library is empty
    @Test
    void testListBooksWhenEmpty() {
        assertTrue(libraryService.listBooks().isEmpty());
    }

    // 9. Test searching books by title
    @Test
    void testSearchBooksByTitle() {
        addBook("Effective Java", "Joshua Bloch", 2018, "1001");
        addBook("Clean Code", "Robert Martin", 2008, "1002");

        List<Book> results =
                libraryService.searchBooksByTitle("Effective");

        assertEquals(1, results.size());
        assertEquals("Effective Java", results.get(0).getTitle());
    }

    // 10. Test case-insensitive book search
    @Test
    void testSearchBooksIsCaseInsensitive() {
        addBook("Effective Java", "Joshua Bloch", 2018, "1001");

        List<Book> results =
                libraryService.searchBooksByTitle("EFFECTIVE");

        assertEquals(1, results.size());
    }

    // 11. Test searching for a nonexistent book
    @Test
    void testSearchBooksWithNoMatches() {
        addBook("Effective Java", "Joshua Bloch", 2018, "1001");

        List<Book> results =
                libraryService.searchBooksByTitle("Python");

        assertTrue(results.isEmpty());
    }

    // 12. Test removing a book
    @Test
    void testRemoveBook() {
        addBook("Effective Java", "Joshua Bloch", 2018, "1001");

        boolean removed = libraryService.removeBook("1001");

        assertTrue(removed);
        assertTrue(libraryService.listBooks().isEmpty());
    }

    // 13. Test removing a nonexistent book
    @Test
    void testRemoveNonexistentBook() {
        assertThrows(BookNotFoundException.class, () -> {
            libraryService.removeBook("9999");
        });
    }

    // 14. Test registering a member
    @Test
    void testRegisterMember() {
        registerMember("Alice", "M001");

        List<Member> members = libraryService.listMembers();

        assertEquals(1, members.size());
        assertEquals("Alice", members.get(0).getName());
    }

    // 15. Test registering duplicate member ID
    @Test
    void testRegisterDuplicateMemberID() {
        registerMember("Alice", "M001");

        assertThrows(IllegalArgumentException.class, () -> {
            registerMember("Bob", "M001");
        });
    }

    // 16. Test listing members
    @Test
    void testListMembers() {
        registerMember("Alice", "M001");
        registerMember("Bob", "M002");

        assertEquals(2, libraryService.listMembers().size());
    }

    // 17. Test borrowing a book
    @Test
    void testBorrowBook() throws BorrowLimitExceededException {
        addBook("Effective Java", "Joshua Bloch", 2018, "1001");
        registerMember("Alice", "M001");

        libraryService.borrowBook("M001", "1001");

        assertFalse(libraryService.listBooks().get(0).isAvailable());
        assertEquals(1,
                libraryService.listMembers().get(0).getBorrowedBooks().size());
    }

    // 18. Test borrowing with nonexistent member
    @Test
    void testBorrowBookWithNonexistentMember() {
        addBook("Effective Java", "Joshua Bloch", 2018, "1001");

        assertThrows(IllegalArgumentException.class, () -> {
            libraryService.borrowBook("M999", "1001");
        });
    }

    // 19. Test borrowing a nonexistent book
    @Test
    void testBorrowNonexistentBook() {
        registerMember("Alice", "M001");

        assertThrows(BookNotFoundException.class, () -> {
            libraryService.borrowBook("M001", "9999");
        });
    }

    // 20. Test borrowing an already borrowed book
    @Test
    void testBorrowAlreadyBorrowedBook()
            throws BorrowLimitExceededException {

        addBook("Effective Java", "Joshua Bloch", 2018, "1001");
        registerMember("Alice", "M001");
        registerMember("Bob", "M002");

        libraryService.borrowBook("M001", "1001");

        assertThrows(BookNotAvailableException.class, () -> {
            libraryService.borrowBook("M002", "1001");
        });
    }

    // 21. Test borrowing more than three books
    @Test
    void testBorrowLimitExceeded()
            throws BorrowLimitExceededException {

        addBook("Book One", "Author One", 2020, "1001");
        addBook("Book Two", "Author Two", 2020, "1002");
        addBook("Book Three", "Author Three", 2020, "1003");
        addBook("Book Four", "Author Four", 2020, "1004");

        registerMember("Alice", "M001");

        libraryService.borrowBook("M001", "1001");
        libraryService.borrowBook("M001", "1002");
        libraryService.borrowBook("M001", "1003");

        assertThrows(BorrowLimitExceededException.class, () -> {
            libraryService.borrowBook("M001", "1004");
        });
    }

    // 22. Test returning a borrowed book
    @Test
    void testReturnBook() throws BorrowLimitExceededException {
        addBook("Effective Java", "Joshua Bloch", 2018, "1001");
        registerMember("Alice", "M001");

        libraryService.borrowBook("M001", "1001");
        libraryService.returnBook("M001", "1001");

        assertTrue(libraryService.listBooks().get(0).isAvailable());
        assertTrue(
                libraryService.listMembers().get(0).getBorrowedBooks().isEmpty()
        );
    }

    // 23. Test returning a book that was not borrowed
    @Test
    void testReturnBookNotBorrowed() {
        addBook("Effective Java", "Joshua Bloch", 2018, "1001");
        registerMember("Alice", "M001");

        assertThrows(IllegalStateException.class, () -> {
            libraryService.returnBook("M001", "1001");
        });
    }

    // 24. Test returning a book using the wrong member ID
    @Test
    void testReturnBookWithWrongMember() throws BorrowLimitExceededException {
        addBook("Effective Java", "Joshua Bloch", 2018, "1001");
        registerMember("Alice", "M001");
        registerMember("Bob", "M002");

        libraryService.borrowBook("M001", "1001");

        assertThrows(IllegalStateException.class, () -> {
            libraryService.returnBook("M002", "1001");
        });
    }

    // 25. Test getting available books
    @Test
    void testGetAvailableBooks()
            throws BorrowLimitExceededException {

        addBook("Effective Java", "Joshua Bloch", 2018, "1001");
        addBook("Clean Code", "Robert Martin", 2008, "1002");

        registerMember("Alice", "M001");

        libraryService.borrowBook("M001", "1001");

        List<Book> availableBooks = libraryService.getAvailableBooks();

        assertEquals(1, availableBooks.size());
        assertEquals("1002", availableBooks.get(0).getIsbn());
    }

    // 26. Test getting borrowed books
    @Test
    void testGetBorrowedBooks()
            throws BorrowLimitExceededException {

        addBook("Effective Java", "Joshua Bloch", 2018, "1001");
        addBook("Clean Code", "Robert Martin", 2008, "1002");

        registerMember("Alice", "M001");

        libraryService.borrowBook("M001", "1001");

        List<Book> borrowedBooks = libraryService.getBorrowedBooks();

        assertEquals(1, borrowedBooks.size());
        assertEquals("1001", borrowedBooks.get(0).getIsbn());
    }

    // 27. Test generating the library report
    @Test
    void testGenerateLibraryReport() {
        addBook("Effective Java", "Joshua Bloch", 2018, "1001");
        addBook("Clean Code", "Robert Martin", 2008, "1002");

        registerMember("Alice", "M001");

        assertDoesNotThrow(() -> libraryService.generateLibraryReport());
    }

    // 28. Test removing a borrowed book
    @Test
    void testRemoveBorrowedBook()
            throws BorrowLimitExceededException {

        addBook("Effective Java", "Joshua Bloch", 2018, "1001");
        registerMember("Alice", "M001");

        libraryService.borrowBook("M001", "1001");

        assertFalse(libraryService.removeBook("1001"));
        assertEquals(1, libraryService.listBooks().size());
    }
}
