
package com.library.controller;

import java.sql.SQLException;
import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.library.model.Book;
import com.library.service.LibraryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final LibraryService libraryService;

    // Constructor injection
    public BookController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    // GET: Retrieve all books
    @GetMapping
    public ResponseEntity<List<Book>> getAllBooks() throws SQLException {
        //return libraryService.listBooks();
        List<Book> books = libraryService.listBooks();

        return ResponseEntity.ok(books);
    }

    // GET: Retrieve a book by ISBN
    @GetMapping("/{isbn}")
    public ResponseEntity<Book> getBookByISBN(
            @PathVariable("isbn") String isbn) throws SQLException {

        Book book = libraryService.getBookByISBN(isbn);

        if (book == null) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .build();
        }

        return ResponseEntity.ok(book);
    }

    // GET: Search books by title
    @GetMapping("/search")
    public ResponseEntity<List<Book>> searchBooksByTitle(
            @RequestParam String title) throws SQLException {

        List<Book> books = libraryService.searchBooksByTitle(title);

        return ResponseEntity.ok(books);
    }

    // POST: Add a new book
    @PostMapping
    public ResponseEntity<String> addBook(@Valid @RequestBody Book book)
            throws SQLException {

        libraryService.addBook(book);

        //return "Book added successfully!";
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body("Book added successfully!");
    }

    // DELETE: Remove a book by ISBN
    @DeleteMapping("/{isbn}")
    public ResponseEntity<Void> removeBook(
            @PathVariable("isbn") String isbn) throws SQLException {

        boolean removed = libraryService.removeBook(isbn);

        if (!removed) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .build();
        }

        return ResponseEntity.noContent().build();
    }
}