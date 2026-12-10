
package com.library.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BookTest {

    @Test
    public void testBookCreation() {

        // Arrange: Create a book
        Book book = new Book(
                "Effective Java",
                "Joshua Bloch",
                2018,
                "1001"
        );

        // Assert: Check book properties
        assertEquals("Effective Java", book.getTitle());
        assertEquals("Joshua Bloch", book.getAuthor());
        assertEquals(2018, book.getYear());
        assertEquals("1001", book.getIsbn());
    }

    @Test
    public void testBookIsAvailableByDefault() {

        Book book = new Book(
                "Clean Code",
                "Robert C. Martin",
                2008,
                "1002"
        );

        assertTrue(book.isAvailable());
    }

    @Test
    public void testBookAvailabilityCanBeChanged() {

        Book book = new Book(
                "Head First Java",
                "Kathy Sierra",
                2022,
                "1003"
        );

        // Mark the book as borrowed
        book.setAvailable(false);

        assertFalse(book.isAvailable());

        // Mark the book as available again
        book.setAvailable(true);

        assertTrue(book.isAvailable());
    }
}
