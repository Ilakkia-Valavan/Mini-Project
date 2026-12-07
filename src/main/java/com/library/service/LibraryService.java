//LibraryService.java


package com.library.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.library.exception.BookNotAvailableException;
import com.library.exception.BookNotFoundException;
import com.library.exception.BorrowLimitExceededException;
import com.library.model.Book;
import com.library.model.Member;

public class LibraryService {

    private Map<String, Book> books;
    private List<Member> members;

    public LibraryService() {
        this.books = new HashMap<>();
        this.members = new ArrayList<>();
    }

    // 1. Add a book
    public void addBook(Book book) {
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

        //Validate Year
        if (book.getYear() <= 0 || book.getYear() > java.time.Year.now().getValue()) {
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

        // Check for duplicate ISBN
        if (books.containsKey(book.getIsbn())) {
            throw new IllegalArgumentException(
                "A book with this ISBN already exists!"
            );
        }




        books.put(book.getIsbn(), book);
    }

    // 2. List all books
    public List<Book> listBooks() {
        return new ArrayList<>(books.values());
    }

    // 3. Search books by title using Streams
    public List<Book> searchBooksByTitle(String title) {
        return books.values().stream()
                .filter(book -> book.getTitle()
                        .toLowerCase()
                        .contains(title.toLowerCase()))
                .toList();
    }

    // 4. Remove a book by ISBN
    public boolean removeBook(String isbn) {
        Book book = books.get(isbn);

        if (book == null) {
            throw new BookNotFoundException(
                "No book found with ISBN: " + isbn
            );
        }

        if (!book.isAvailable()) {
            return false;
        }

        books.remove(isbn);
        return true;
    }

    // Register a new member
    public void registerMember(Member member) {

        boolean memberExists = members.stream()
                .anyMatch(existingMember ->
                        existingMember.getMemberId()
                                .equals(member.getMemberId()));

        if (memberExists) {
            throw new IllegalArgumentException(
                    "A member with this ID already exists!"
            );
        }

        members.add(member);
    }

    // List all registered members
    public List<Member> listMembers() {
        return new ArrayList<>(members);
    }

    //borrow a book
    public void borrowBook(String memberId, String isbn)
        throws BorrowLimitExceededException 
        {

        // Find the member
        Member member = members.stream()
                .filter(m -> m.getMemberId().equals(memberId))
                .findFirst()
                .orElse(null);

        if (member == null) {
            throw new IllegalArgumentException(
                    "Member not found!"
            );
        }

        // Find the book
        Book book = books.get(isbn);

        if (book == null) {
            throw new BookNotFoundException( "No book found with ISBN: " + isbn);
        }

        // Check whether the book is available
        if (!book.isAvailable()) {
            throw new BookNotAvailableException(
            "The book is currently borrowed: " + book.getTitle()
        );
        }

        // Let the member borrow the book
        boolean borrowed = member.borrowBook(isbn);

        if (!borrowed) {
            throw new IllegalStateException(
                    "This member has already borrowed this book!"
            );
        }

        // Update the book's availability
        book.setAvailable(false);

        System.out.println("Book borrowed successfully!");
    }

    public void returnBook(String memberId, String isbn) 
    {

        // Find the member
        Member member = members.stream()
                .filter(m -> m.getMemberId().equals(memberId))
                .findFirst()
                .orElse(null);

        if (member == null) {
            throw new IllegalArgumentException(
                    "Member not found!"
            );
        }

        // Find the book
        Book book = books.get(isbn);

        if (book == null) {
            throw new BookNotFoundException(
                "No book found with ISBN: " + isbn
            );
        }

        // Check whether the member actually borrowed this book
        boolean returned = member.returnBook(isbn);

        if (!returned) {
            throw new IllegalStateException(
                    "This member has not borrowed this book!"
            );
        }

        // Update the book's availability
        book.setAvailable(true);

        System.out.println("Book returned successfully!");
    }


    // List all available books
    public List<Book> getAvailableBooks() 
    {

        return books.values().stream()
                .filter(Book::isAvailable)
                .toList();
    }

    // List all borrowed books
    public List<Book> getBorrowedBooks() 
    {

        return books.values().stream()
                .filter(book -> !book.isAvailable())
                .toList();
    }

    // Generate a library summary
    public void generateLibraryReport() 
    {

        long totalBooks = books.values().stream()
                .count();

        long availableBooks = books.values().stream()
                .filter(Book::isAvailable)
                .count();

        long borrowedBooks = books.values().stream()
                .filter(book -> !book.isAvailable())
                .count();

        System.out.println("\n===== LIBRARY REPORT =====");
        System.out.println("Total books: " + totalBooks);
        System.out.println("Available books: " + availableBooks);
        System.out.println("Borrowed books: " + borrowedBooks);
        System.out.println("==========================");
    }


}
