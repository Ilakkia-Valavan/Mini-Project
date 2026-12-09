
package com.library.model;


import java.time.LocalDateTime;

public class BorrowedBook {

    private String memberId;
    private String memberName;
    private String memberEmail;

    private String isbn;
    private String title;
    private String author;
    private int year;

    private LocalDateTime borrowedAt;

    public BorrowedBook(
            String memberId,
            String memberName,
            String memberEmail,
            String isbn,
            String title,
            String author,
            int year,
            LocalDateTime borrowedAt) {

        this.memberId = memberId;
        this.memberName = memberName;
        this.memberEmail = memberEmail;

        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.year = year;

        this.borrowedAt = borrowedAt;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public String getMemberEmail() {
        return memberEmail;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getYear() {
        return year;
    }

    public LocalDateTime getBorrowedAt() {
        return borrowedAt;
    }

    @Override
    public String toString() {
        return "BorrowedBook{" +
                "memberId='" + memberId + '\'' +
                ", memberName='" + memberName + '\'' +
                ", isbn='" + isbn + '\'' +
                ", title='" + title + '\'' +
                ", borrowedAt=" + borrowedAt +
                '}';
    }
}
