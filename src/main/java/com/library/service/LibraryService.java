package com.library.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import com.library.model.Book;
import com.library.model.Member;

public class LibraryService {
    //add, list, search, and remove books
    //register members and list them
    //let members borrow and return books (no more than 3 books at a time)

    private HashMap<String, Book> books;
    private List<Member> members;

    public LibraryService() {
        this.books = new HashMap<>();
        this.members = new ArrayList<>();
    }

    //function to add books
    public void addBook(Book book) {
        books.put(book.getIsbn(), book);
    }

    //function to list all books
    public List<Book> listBooks() {
        return new ArrayList<>(books.values());
    }

    //function to search for a book by title
    public List<Book> searchBooksByTitle(String title) 
    {
        List<Book> result = books.values().stream()
                .filter(book -> book.getTitle().toLowerCase().contains(title.toLowerCase()))
                .toList();
        return result;
    }

    //function to remove a book by ISBN
    public void removeBook(String isbn) {
        books.remove(isbn);
    }   

    //function to register a new member
    public void registerMember(Member member) {
        members.add(member);
    }

    //function to list all members
    public List<Member> listMembers() {
        return new ArrayList<>(members);
    }

    //function to let a member borrow a book
    public boolean borrowBook(String memberId, String isbn) {
        Member member = members.stream()
                .filter(m -> m.getId().equals(memberId))
                .findFirst()
                .orElse(null);

        if (member == null) {
            System.out.println("Member not found.");
            return false;
        }

        Book book = books.get(isbn);
        if (book == null) {
            System.out.println("Book not found.");
            return false;
        }

        try {
            member.borrowBook(book);
            return true;
        } catch (BorrowLimitExceeded e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    //function to let a member return a book
    public boolean returnBook(String memberId, String isbn) {
        Member member = members.stream()
                .filter(m -> m.getId().equals(memberId))
                .findFirst()
                .orElse(null);

        if (member == null) {
            System.out.println("Member not found.");
            return false;
        }

        Book book = books.get(isbn);
        if (book == null) {
            System.out.println("Book not found.");
            return false;
        }

        member.returnBook(book);
        return true;
    }

}
