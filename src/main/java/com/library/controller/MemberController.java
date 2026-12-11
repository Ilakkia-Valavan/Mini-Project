package com.library.controller;

import java.sql.SQLException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

import jakarta.validation.Valid;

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
    public ResponseEntity<List<Member>> getAllMembers()
            throws SQLException {

        List<Member> members = libraryService.listMembers();

        return ResponseEntity.ok(members);
    }

    // GET: Retrieve a member by ID
    @GetMapping("/{memberId}")
    public ResponseEntity<Member> getMemberByID(
            @PathVariable("memberId") String memberId) throws SQLException {

        Member member = libraryService.getMemberById(memberId);

        return ResponseEntity.ok(member);
    }

    // POST: Register a new member
    @PostMapping
    public ResponseEntity<String> registerMember(
            @Valid @RequestBody Member member) throws SQLException {

        libraryService.registerMember(member);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Member registered successfully!");
    }

    // DELETE: Remove a member by their member ID
    @DeleteMapping("/{memberId}")
    public ResponseEntity<Void> removeMember(
            @PathVariable("memberId") String memberId) throws SQLException {

        boolean removed = libraryService.removeMember(memberId);

        if (!removed) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .build();
        }

        return ResponseEntity.noContent().build();
    }

    // GET: Retrieve the number of books borrowed by a member
    @GetMapping("/{memberId}/borrowed-books")
    public ResponseEntity<Integer> getBorrowedBookCount(
            @PathVariable String memberId) throws SQLException {

        int borrowedCount = libraryService.getBorrowedBookCount(memberId);

        return ResponseEntity.ok(borrowedCount);
    }

    // POST: Borrow a book
    @PostMapping("/{memberId}/borrow/{isbn}")
    public ResponseEntity<String> borrowBook(
            @PathVariable String memberId,
            @PathVariable String isbn)
            throws SQLException, BorrowLimitExceededException {

        libraryService.borrowBook(memberId, isbn);

        return ResponseEntity
                .ok("Book borrowed successfully!");
    }

    // POST: Return a borrowed book
    @PostMapping("/{memberId}/return/{isbn}")
    public ResponseEntity<String> returnBook(
            @PathVariable String memberId,
            @PathVariable String isbn)
            throws SQLException {

        libraryService.returnBook(memberId, isbn);

        return ResponseEntity
                .ok("Book returned successfully!");
    }
}
