
package com.library.model;

import org.junit.jupiter.api.Test;

import com.library.exception.BorrowLimitExceededException;

import static org.junit.jupiter.api.Assertions.*;

public class MemberTest {

    @Test
    public void testMemberCreation() {

        // Arrange: Create a member
        Member member = new Member(
                "Alice Johnson",
                "M001",
                "alice@example.com"
        );

        // Assert: Check member details
        assertEquals("Alice Johnson", member.getName());
        assertEquals("M001", member.getMemberId());
        assertEquals("alice@example.com", member.getEmail());

        // A newly registered member should have no borrowed books
        assertTrue(member.getBorrowedBooks().isEmpty());
    }

    @Test
    public void testMemberCanBorrowBook() throws BorrowLimitExceededException {

        Member member = new Member(
                "Alice Johnson",
                "M001",
                "alice@example.com"
        );

        // Borrow a book
        boolean result = member.borrowBook("1001");

        assertTrue(result);
        assertTrue(member.getBorrowedBooks().contains("1001"));
        assertEquals(1, member.getBorrowedBooks().size());
    }

    @Test
    public void testMemberCanReturnBook() throws BorrowLimitExceededException {

        Member member = new Member(
                "Alice Johnson",
                "M001",
                "alice@example.com"
        );

        // First borrow the book
        member.borrowBook("1001");

        // Return the book
        boolean result = member.returnBook("1001");

        assertTrue(result);
        assertFalse(member.getBorrowedBooks().contains("1001"));
        assertEquals(0, member.getBorrowedBooks().size());
    }

    @Test
    public void testMemberCannotReturnBookNotBorrowed() {

        Member member = new Member(
                "Alice Johnson",
                "M001",
                "alice@example.com"
        );

        // Attempt to return a book that was never borrowed
        boolean result = member.returnBook("1001");

        assertFalse(result);
        assertTrue(member.getBorrowedBooks().isEmpty());
    }

    @Test
    public void testMemberCannotBorrowSameBookTwice()
            throws BorrowLimitExceededException {

        Member member = new Member(
                "Alice Johnson",
                "M001",
                "alice@example.com"
        );

        // First borrowing attempt
        boolean firstAttempt = member.borrowBook("1001");

        // Second borrowing attempt
        boolean secondAttempt = member.borrowBook("1001");

        assertTrue(firstAttempt);
        assertFalse(secondAttempt);

        // The book should only appear once
        assertEquals(1, member.getBorrowedBooks().size());
    }

    @Test
    public void testMemberCanBorrowMaximumThreeBooks()
            throws BorrowLimitExceededException {

        Member member = new Member(
                "Alice Johnson",
                "M001",
                "alice@example.com"
        );

        // Borrow three different books
        member.borrowBook("1001");
        member.borrowBook("1002");
        member.borrowBook("1003");

        assertEquals(3, member.getBorrowedBooks().size());
    }

    @Test
    public void testMemberCannotBorrowMoreThanThreeBooks()
            throws BorrowLimitExceededException {

        Member member = new Member(
                "Alice Johnson",
                "M001",
                "alice@example.com"
        );

        // Borrow the maximum three books
        member.borrowBook("1001");
        member.borrowBook("1002");
        member.borrowBook("1003");

        // Attempt to borrow a fourth book
        assertThrows(
                BorrowLimitExceededException.class,
                () -> member.borrowBook("1004")
        );

        // Confirm that the fourth book was not added
        assertEquals(3, member.getBorrowedBooks().size());
        assertFalse(member.getBorrowedBooks().contains("1004"));
    }
}
