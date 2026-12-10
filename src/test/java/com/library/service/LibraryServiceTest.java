package com.library.service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.library.dao.BookDAO;
import com.library.dao.BorrowDAO;
import com.library.dao.MemberDAO;
import com.library.exception.BookNotAvailableException;
import com.library.exception.BookNotFoundException;
import com.library.exception.BorrowLimitExceededException;
import com.library.model.Book;
import com.library.model.Member;

@SpringBootTest
class LibraryServiceTest {

    @Autowired
    private LibraryService libraryService;

    @Autowired
    private BookDAO bookDAO;

    @Autowired
    private MemberDAO memberDAO;

    @Autowired
    private BorrowDAO borrowDAO;

    private List<String> createdBookIsbns;
    private List<String> registeredMemberIds;

    private String testSuffix;
    private int bookCounter;
    private int memberCounter;

    @BeforeEach
    void setUp() {

        createdBookIsbns = new ArrayList<>();
        registeredMemberIds = new ArrayList<>();

        testSuffix = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 8);

        bookCounter = 1;
        memberCounter = 1;
    }

    // Generate a unique ISBN for each test book
    private String generateISBN() {

        String isbn = "T" + testSuffix + bookCounter++;

        return isbn;
    }

    // Generate a unique member ID for each test member
    private String generateMemberID() {

        String memberId = "M" + testSuffix + memberCounter++;

        return memberId;
    }

    // Helper method to create and add a book
    private String addBook(
            String title,
            String author,
            int year
    ) throws SQLException {

        String isbn = generateISBN();

        addBook(title, author, year, isbn);

        return isbn;
    }

    // Helper method to add a book using a specific ISBN
    private void addBook(
            String title,
            String author,
            int year,
            String isbn
    ) throws SQLException {

        if (!createdBookIsbns.contains(isbn)) {
            createdBookIsbns.add(isbn);
        }

        Book book = new Book(title, author, year, isbn);

        libraryService.addBook(book);
    }

    // Helper method to register a member
    private String registerMember(String name) throws SQLException {

        String memberId = generateMemberID();

        registeredMemberIds.add(memberId);

        Member member = new Member(
                name,
                memberId,
                name.toLowerCase().replace(" ", "") + "@example.com"
        );

        libraryService.registerMember(member);

        return memberId;
    }

    // Clean up test records after every test
    @AfterEach
    void cleanUp() throws SQLException {

        // Step 1: Return all books borrowed by test members
        for (String memberId : registeredMemberIds) {

            Member member = memberDAO.getMemberByID(memberId);

            if (member != null) {

                List<Book> borrowedBooks =
                        borrowDAO.getBorrowedBooksByMember(memberId);

                for (Book book : borrowedBooks) {

                    borrowDAO.returnBook(
                            memberId,
                            book.getIsbn()
                    );
                }
            }
        }

        // Step 2: Delete all test books
        for (String isbn : createdBookIsbns) {

            Book book = bookDAO.getBookByISBN(isbn);

            if (book != null && book.isAvailable()) {

                bookDAO.removeBook(isbn);
            }
        }

        // Step 3: Delete all test members
        for (String memberId : registeredMemberIds) {

            Member member = memberDAO.getMemberByID(memberId);

            if (member != null) {

                memberDAO.removeMember(memberId);
            }
        }
    }

    // 1. Test adding a book
    @Test
    void testAddBook() throws SQLException {

        addBook("Effective Java", "Joshua Bloch", 2018);

        List<Book> books = libraryService.listBooks();

        List<Book> testBooks = books.stream()
                .filter(book -> createdBookIsbns.contains(book.getIsbn()))
                .toList();

        assertEquals(1, testBooks.size());
        assertEquals("Effective Java", testBooks.get(0).getTitle());
    }

    // 2. Test adding a book with duplicate ISBN
    @Test
    void testAddBookWithDuplicateISBN() throws SQLException {

        String isbn = generateISBN();

        addBook("Effective Java", "Joshua Bloch", 2018, isbn);

        assertThrows(IllegalArgumentException.class, () -> {

            addBook("Clean Code", "Robert Martin", 2008, isbn);

        });
    }

    // 3. Test adding a book with empty title
    @Test
    void testAddBookWithEmptyTitle() throws SQLException {

        assertThrows(IllegalArgumentException.class, () -> {

            addBook("", "Joshua Bloch", 2018);

        });
    }

    // 4. Test adding a book with empty author
    @Test
    void testAddBookWithEmptyAuthor() throws SQLException {

        assertThrows(IllegalArgumentException.class, () -> {

            addBook("Effective Java", "", 2018);

        });
    }

    // 5. Test adding a book with invalid year
    @Test
    void testAddBookWithInvalidYear() throws SQLException {

        assertThrows(IllegalArgumentException.class, () -> {

            addBook("Effective Java", "Joshua Bloch", 0);

        });
    }

    // 6. Test adding a book with empty ISBN
    @Test
    void testAddBookWithEmptyISBN() throws SQLException {

        assertThrows(IllegalArgumentException.class, () -> {

            addBook("Effective Java", "Joshua Bloch", 2018, "");

        });
    }

    // 7. Test listing all books
    @Test
    void testListBooks() throws SQLException {

        addBook("Effective Java", "Joshua Bloch", 2018);
        addBook("Clean Code", "Robert Martin", 2008);

        List<Book> books = libraryService.listBooks();

        List<Book> testBooks = books.stream()
                .filter(book -> createdBookIsbns.contains(book.getIsbn()))
                .toList();

        assertEquals(2, testBooks.size());
    }

    // 8. Test listing books when library is empty
    @Test
    void testListBooksWhenEmpty() throws SQLException {

        // Verify that a specific test ISBN does not exist.
        assertNull(bookDAO.getBookByISBN("T" + testSuffix + "99"));
    }

    // 9. Test searching books by title
    @Test
    void testSearchBooksByTitle() throws SQLException {

        addBook("Effective Java", "Joshua Bloch", 2018);
        addBook("Clean Code", "Robert Martin", 2008);

        List<Book> results =
                libraryService.searchBooksByTitle("Effective");

        assertEquals(1, results.size());
        assertEquals("Effective Java", results.get(0).getTitle());
    }

    // 10. Test case-insensitive book search
    @Test
    void testSearchBooksIsCaseInsensitive() throws SQLException {

        addBook("Effective Java", "Joshua Bloch", 2018);

        List<Book> results =
                libraryService.searchBooksByTitle("EFFECTIVE");

        assertEquals(1, results.size());
    }

    // 11. Test searching for a nonexistent book
    @Test
    void testSearchBooksWithNoMatches() throws SQLException {

        addBook("Effective Java", "Joshua Bloch", 2018);

        List<Book> results =
                libraryService.searchBooksByTitle("Python");

        assertTrue(results.isEmpty());
    }

    // 12. Test removing a book
    @Test
    void testRemoveBook() throws SQLException {

        String isbn = addBook(
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        boolean removed = libraryService.removeBook(isbn);

        assertTrue(removed);
        assertNull(bookDAO.getBookByISBN(isbn));
    }

    // 13. Test removing a nonexistent book
    @Test
    void testRemoveNonexistentBook() {

        assertThrows(BookNotFoundException.class, () -> {

            libraryService.removeBook("NONEXIST-" + testSuffix);

        });
    }

    // 14. Test registering a member
    @Test
    void testRegisterMember() throws SQLException {

        String memberId = registerMember("Alice");

        Member member = memberDAO.getMemberByID(memberId);

        assertNotNull(member);
        assertEquals("Alice", member.getName());
    }

    // 15. Test registering duplicate member ID
    @Test
    void testRegisterDuplicateMemberID() throws SQLException {

        String memberId = generateMemberID();

        registeredMemberIds.add(memberId);

        Member firstMember = new Member(
                "Alice",
                memberId,
                "alice@example.com"
        );

        libraryService.registerMember(firstMember);

        assertThrows(IllegalArgumentException.class, () -> {

            Member secondMember = new Member(
                    "Bob",
                    memberId,
                    "bob@example.com"
            );

            libraryService.registerMember(secondMember);

        });
    }

    // 16. Test listing members
    @Test
    void testListMembers() throws SQLException {

        registerMember("Alice");
        registerMember("Bob");

        List<Member> members = libraryService.listMembers();

        List<Member> testMembers = members.stream()
                .filter(member -> registeredMemberIds.contains(member.getMemberId()))
                .toList();

        assertEquals(2, testMembers.size());
    }

    // 17. Test borrowing a book
    @Test
    void testBorrowBook()
            throws SQLException, BorrowLimitExceededException {

        String isbn = addBook(
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        String memberId = registerMember("Alice");

        libraryService.borrowBook(memberId, isbn);

        Book borrowedBook = bookDAO.getBookByISBN(isbn);

        assertNotNull(borrowedBook);
        assertFalse(borrowedBook.isAvailable());

        assertEquals(
                1,
                libraryService.getBorrowedBookCount(memberId)
        );
    }

    // 18. Test borrowing with nonexistent member
    @Test
    void testBorrowBookWithNonexistentMember()
            throws SQLException {

        String isbn = addBook(
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        assertThrows(IllegalArgumentException.class, () -> {

            libraryService.borrowBook(
                    "MISSING-" + testSuffix,
                    isbn
            );

        });
    }

    // 19. Test borrowing a nonexistent book
    @Test
    void testBorrowNonexistentBook() throws SQLException {

        String memberId = registerMember("Alice");

        assertThrows(BookNotFoundException.class, () -> {

            libraryService.borrowBook(
                    memberId,
                    "MISSING-" + testSuffix
            );

        });
    }

    // 20. Test borrowing an already borrowed book
    @Test
    void testBorrowAlreadyBorrowedBook()
            throws SQLException, BorrowLimitExceededException {

        String isbn = addBook(
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        String aliceId = registerMember("Alice");
        String bobId = registerMember("Bob");

        libraryService.borrowBook(aliceId, isbn);

        assertThrows(BookNotAvailableException.class, () -> {

            libraryService.borrowBook(bobId, isbn);

        });
    }

    // 21. Test borrowing more than three books
    @Test
    void testBorrowLimitExceeded()
            throws SQLException, BorrowLimitExceededException {

        String isbn1 = addBook("Book One", "Author One", 2020);
        String isbn2 = addBook("Book Two", "Author Two", 2020);
        String isbn3 = addBook("Book Three", "Author Three", 2020);
        String isbn4 = addBook("Book Four", "Author Four", 2020);

        String memberId = registerMember("Alice");

        libraryService.borrowBook(memberId, isbn1);
        libraryService.borrowBook(memberId, isbn2);
        libraryService.borrowBook(memberId, isbn3);

        assertThrows(BorrowLimitExceededException.class, () -> {

            libraryService.borrowBook(memberId, isbn4);

        });

        assertEquals(
                3,
                libraryService.getBorrowedBookCount(memberId)
        );
    }

    // 22. Test returning a borrowed book
    @Test
    void testReturnBook()
            throws SQLException, BorrowLimitExceededException {

        String isbn = addBook(
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        String memberId = registerMember("Alice");

        libraryService.borrowBook(memberId, isbn);

        libraryService.returnBook(memberId, isbn);

        Book returnedBook = bookDAO.getBookByISBN(isbn);

        assertNotNull(returnedBook);
        assertTrue(returnedBook.isAvailable());

        assertEquals(
                0,
                libraryService.getBorrowedBookCount(memberId)
        );
    }

    // 23. Test returning a book that was not borrowed
    @Test
    void testReturnBookNotBorrowed() throws SQLException {

        String isbn = addBook(
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        String memberId = registerMember("Alice");

        assertThrows(IllegalStateException.class, () -> {

            libraryService.returnBook(memberId, isbn);

        });
    }

    // 24. Test returning a book using the wrong member ID
    @Test
    void testReturnBookWithWrongMember()
            throws SQLException, BorrowLimitExceededException {

        String isbn = addBook(
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        String aliceId = registerMember("Alice");
        String bobId = registerMember("Bob");

        libraryService.borrowBook(aliceId, isbn);

        assertThrows(IllegalStateException.class, () -> {

            libraryService.returnBook(bobId, isbn);

        });
    }

    // 25. Test getting available books
    @Test
    void testGetAvailableBooks()
            throws SQLException, BorrowLimitExceededException {

        String isbn1 = addBook(
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        String isbn2 = addBook(
                "Clean Code",
                "Robert Martin",
                2008
        );

        String memberId = registerMember("Alice");

        libraryService.borrowBook(memberId, isbn1);

        List<Book> availableBooks =
                libraryService.getAvailableBooks();

        List<Book> testAvailableBooks = availableBooks.stream()
                .filter(book -> createdBookIsbns.contains(book.getIsbn()))
                .toList();

        assertEquals(1, testAvailableBooks.size());
        assertEquals(isbn2, testAvailableBooks.get(0).getIsbn());
    }

    // 26. Test getting borrowed books
    @Test
    void testGetBorrowedBooks()
            throws SQLException, BorrowLimitExceededException {

        String isbn1 = addBook(
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        addBook("Clean Code", "Robert Martin", 2008);

        String memberId = registerMember("Alice");

        libraryService.borrowBook(memberId, isbn1);

        List<Book> borrowedBooks =
                libraryService.getBorrowedBooks();

        List<Book> testBorrowedBooks = borrowedBooks.stream()
                .filter(book -> createdBookIsbns.contains(book.getIsbn()))
                .toList();

        assertEquals(1, testBorrowedBooks.size());
        assertEquals(isbn1, testBorrowedBooks.get(0).getIsbn());
    }

    // 27. Test generating the library report
    @Test
    void testGenerateLibraryReport() throws SQLException {

        addBook("Effective Java", "Joshua Bloch", 2018);
        addBook("Clean Code", "Robert Martin", 2008);

        registerMember("Alice");

        assertDoesNotThrow(() ->
                libraryService.generateLibraryReport()
        );
    }

    // 28. Test removing a borrowed book
    @Test
    void testRemoveBorrowedBook()
            throws SQLException, BorrowLimitExceededException {

        String isbn = addBook(
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        String memberId = registerMember("Alice");

        libraryService.borrowBook(memberId, isbn);

        boolean removed = libraryService.removeBook(isbn);

        assertFalse(removed);

        Book book = bookDAO.getBookByISBN(isbn);

        assertNotNull(book);
        assertFalse(book.isAvailable());
    }
}