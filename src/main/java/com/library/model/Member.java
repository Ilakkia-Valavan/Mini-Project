//Member.java
package com.library.model;

import java.util.HashSet;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import com.library.exception.BorrowLimitExceededException;

public class Member {

    @NotBlank(message = "Member name is required")
    private String name;

    @NotBlank(message = "Member ID is required")
    private String memberId;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    private String email;

    private HashSet<String> borrowedBooks;

    public Member(String name, String memberId, String email) {
        this.name = name;
        this.memberId = memberId;
        this.email = email;
        this.borrowedBooks = new HashSet<>();
    }

    public String getName() {
        return name;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getEmail() {
        return email;
    }

    public HashSet<String> getBorrowedBooks() {
        return borrowedBooks;
    }

    // Borrow a book
    public boolean borrowBook(String isbn)
            throws BorrowLimitExceededException {

        if (borrowedBooks.size() >= 3) {
            throw new BorrowLimitExceededException(
                "You cannot borrow more than 3 books!"
            );
        }

        return borrowedBooks.add(isbn);
    }

    // Return a book
    public boolean returnBook(String isbn) {
        return borrowedBooks.remove(isbn);
    }
}
