package com.library.model;

import java.util.HashSet;

public class Member {
    private String name;
    private String memberId;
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

}
