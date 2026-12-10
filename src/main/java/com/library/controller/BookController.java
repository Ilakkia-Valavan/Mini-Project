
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

import com.library.model.Book;
import com.library.service.LibraryService;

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
    public List<Book> getAllBooks() throws SQLException {
        return libraryService.listBooks();
    }

    // GET: Retrieve a book by ISBN
    /* 
    @GetMapping("/{isbn}")
    public Book getBookByISBN(@PathVariable String isbn)
            throws SQLException {

        return libraryService.getBookByISBN(isbn);
    }
    */

    // GET: Search books by title
    @GetMapping("/search")
    public List<Book> searchBooksByTitle(@RequestParam String title)
            throws SQLException {

        return libraryService.searchBooksByTitle(title);
    }

    // POST: Add a new book
    @PostMapping
    public String addBook(@RequestBody Book book)
            throws SQLException {

        libraryService.addBook(book);

        return "Book added successfully!";
    }

    // DELETE: Remove a book by ISBN
    @DeleteMapping("/{isbn}")
    public String removeBook(@PathVariable String isbn)
            throws SQLException {

        boolean removed = libraryService.removeBook(isbn);

        if (!removed) {
            return "Book cannot be removed because it is currently borrowed!";
        }

        return "Book removed successfully!";
    }
}
