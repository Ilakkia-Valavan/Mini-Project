
package com.library.controller;

import java.sql.SQLException;
import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.library.exception.BorrowLimitExceededException;
import com.library.model.Member;
import com.library.service.LibraryService;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final LibraryService libraryService;

    // Constructor injection
    public MemberController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    // GET: Retrieve all members
    @GetMapping
    public List<Member> getAllMembers() throws SQLException {

        return libraryService.listMembers();
    }

    // GET: Retrieve a member by ID
    @GetMapping("/{memberId}")
    public Member getMemberByID(@PathVariable String memberId)
            throws SQLException {

        return libraryService.getMemberByID(memberId);
    }

    // POST: Register a new member
    @PostMapping
    public String registerMember(@RequestBody Member member)
            throws SQLException {

        libraryService.registerMember(member);

        return "Member registered successfully!";
    }

    // DELETE: Remove a member by their member ID
    @DeleteMapping("/{memberId}")
    public String removeMember(@PathVariable String memberId)
            throws SQLException {

        boolean removed = libraryService.removeMember(memberId);

        if (!removed) {
            return "Member could not be removed.";
        }

        return "Member removed successfully!";
    }

    // GET: Retrieve the number of books borrowed by a member
    @GetMapping("/{memberId}/borrowed-books")
    public int getBorrowedBookCount(@PathVariable String memberId)
            throws SQLException {

        return libraryService.getBorrowedBookCount(memberId);
    }

    // POST: Borrow a book
    @PostMapping("/{memberId}/borrow/{isbn}")
    public String borrowBook(
            @PathVariable String memberId,
            @PathVariable String isbn)
            throws SQLException, BorrowLimitExceededException {

        libraryService.borrowBook(memberId, isbn);

        return "Book borrowed successfully!";
    }

    // POST: Return a borrowed book
    @PostMapping("/{memberId}/return/{isbn}")
    public String returnBook(
            @PathVariable String memberId,
            @PathVariable String isbn)
            throws SQLException {

        libraryService.returnBook(memberId, isbn);

        return "Book returned successfully!";
    }
}
