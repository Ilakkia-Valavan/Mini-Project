package com.library.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.library.dao.BookDAO;
import com.library.dao.BorrowDAO;
import com.library.dao.MemberDAO;
import com.library.dao.ReportDAO;
import com.library.exception.BookNotFoundException;
import com.library.exception.BorrowLimitExceededException;
import com.library.model.Book;
import com.library.model.Member;

import org.springframework.stereotype.Service;


@Service
public class LibraryService {

    private final BookDAO bookDAO;
    private final MemberDAO memberDAO;
    private final BorrowDAO borrowDAO;
    private final ReportDAO reportDAO;

    // Constructor injection
    public LibraryService(
            BookDAO bookDAO,
            MemberDAO memberDAO,
            BorrowDAO borrowDAO,
            ReportDAO reportDAO) {

        this.bookDAO = bookDAO;
        this.memberDAO = memberDAO;
        this.borrowDAO = borrowDAO;
        this.reportDAO = reportDAO;
    }

    // 1. Add a book
    public void addBook(Book book) throws SQLException {

        // Validate book title
        if (book.getTitle() == null || book.getTitle().isBlank()) {
            throw new IllegalArgumentException(
                    "Book title cannot be empty!"
            );
        }

        // Validate author name
        if (book.getAuthor() == null || book.getAuthor().isBlank()) {
            throw new IllegalArgumentException(
                    "Author name cannot be empty!"
            );
        }

        // Validate publication year
        if (book.getYear() <= 0 ||
                book.getYear() > java.time.Year.now().getValue()) {
            throw new IllegalArgumentException(
                    "Invalid publication year!"
            );
        }

        // Validate ISBN
        if (book.getIsbn() == null || book.getIsbn().isBlank()) {
            throw new IllegalArgumentException(
                    "ISBN cannot be empty!"
            );
        }

        // Check for duplicate ISBN in the database
        Book existingBook = bookDAO.getBookByISBN(book.getIsbn());

        if (existingBook != null) {
            throw new IllegalArgumentException(
                    "A book with this ISBN already exists!"
            );
        }

        // Save the book to PostgreSQL
        bookDAO.addBook(book);
    }


    // 2. List all books
    public List<Book> listBooks() throws SQLException {

        return bookDAO.getAllBooks();
    }

    // Get a book by ISBN
    public Book getBookByISBN(String isbn) throws SQLException {

        Book book = bookDAO.getBookByISBN(isbn);

        if (book == null) {
            throw new BookNotFoundException(
                    "No book found with ISBN: " + isbn
            );
        }

        return book;
    }

    // 3. Search for books by title
    public List<Book> searchBooksByTitle(String title)
            throws SQLException {

        return bookDAO.getAllBooks().stream()
                .filter(book -> book.getTitle()
                        .toLowerCase()
                        .contains(title.toLowerCase()))
                .toList();
    }


    // 4. Remove a book by ISBN
    public boolean removeBook(String isbn) throws SQLException {

        // Find the book in the database
        Book book = bookDAO.getBookByISBN(isbn);

        // Check whether the book exists
        if (book == null) {
            throw new BookNotFoundException(
                    "No book found with ISBN: " + isbn
            );
        }

        // Prevent removal of borrowed books
        if (!book.isAvailable()) {
            return false;
        }

        // Delete the book from PostgreSQL
        return bookDAO.removeBook(isbn);
    }


    // 1. Register a new member
    public void registerMember(Member member) throws SQLException {

        // Check whether the member already exists in the database
        Member existingMember =
                memberDAO.getMemberByID(member.getMemberId());

        if (existingMember != null) {
            throw new IllegalArgumentException(
                    "A member with this ID already exists!"
            );
        }

        // Register the member in PostgreSQL
        memberDAO.addMember(member);
    }


    // 2. List all registered members
    public List<Member> listMembers() throws SQLException {

        return memberDAO.getAllMembers();
    }

    // 2.2.1 Get a member by their member ID
    public Member getMemberById(String memberId) throws SQLException {
        Member member = memberDAO.getMemberByID(memberId);

        if (member == null) {
            throw new IllegalArgumentException(
                    "No member found with ID: " + memberId
            );
        }

        return member;
    }

    // 2.2.2 Remove a member by their member ID
    public boolean removeMember(String memberId) throws SQLException {

        Member member = memberDAO.getMemberByID(memberId);

        if (member == null) {
            throw new IllegalArgumentException(
                    "No member found with ID: " + memberId
            );
        }

        return memberDAO.removeMember(memberId);
    }


    // 3. Borrow a book
    public void borrowBook(String memberId, String isbn)
            throws SQLException, BorrowLimitExceededException {

        // Delegate the borrowing operation to BorrowDAO
        borrowDAO.borrowBook(memberId, isbn);

        // System.out.println("Book borrowed successfully!");
    }


    // 4. Return a book
    public void returnBook(String memberId, String isbn)
            throws SQLException {

        // Delegate the return operation to BorrowDAO
        borrowDAO.returnBook(memberId, isbn);

        //System.out.println("Book returned successfully!");
    }


    // 1. List all available books
    
    public List<Book> getAvailableBooks() throws SQLException {

        return bookDAO.getAllBooks().stream()
                .filter(Book::isAvailable)
                .toList();
    }


    // 2. List all borrowed books
    
    public List<Book> getBorrowedBooks() throws SQLException {

        return bookDAO.getAllBooks().stream()
                .filter(book -> !book.isAvailable())
                .toList();
    }

    // 3. Get the number of books borrowed by a member
    public int getBorrowedBookCount(String memberId) throws SQLException {

        return borrowDAO.getBorrowedBookCount(memberId);
    }


    // Generate a library summary
    public Map<String, Integer> generateLibraryReport() throws SQLException {

        // Retrieve library statistics from PostgreSQL
        Map<String, Integer> report =
                reportDAO.getLibrarySummary();

        return report;
    }


}
