//Main.java


package com.library;

import java.util.List;
import java.util.Scanner;

import com.library.exception.BookNotAvailableException;
import com.library.exception.BookNotFoundException;
import com.library.exception.BorrowLimitExceededException;
import com.library.model.Book;
import com.library.model.Member;
import com.library.service.LibraryService;

public class Main {

    private static void addBook(Scanner scanner, LibraryService libraryService) {

        System.out.println("\n========== ADD A BOOK ==========");

        System.out.print("Enter book title: ");
        String title = scanner.nextLine();

        System.out.print("Enter author name: ");
        String author = scanner.nextLine();

        System.out.print("Enter publication year: ");
        int year;

        try {
            year = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid year. Please enter a valid number.");
            return;
        }

        System.out.print("Enter ISBN: ");
        String isbn = scanner.nextLine();

        Book book = new Book(title, author, year, isbn);

        try {
            libraryService.addBook(book);
            System.out.println("Book added successfully!");

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void listBooks(LibraryService libraryService) {

        System.out.println("\n========== ALL BOOKS ==========");

        // Retrieve all books from LibraryService
        List<Book> books = libraryService.listBooks();

        // Check whether the library is empty
        if (books.isEmpty()) {
            System.out.println("No books found in the library.");
            return;
        }

        // Display each book
        for (Book book : books) {

            System.out.println("\nTitle: " + book.getTitle());
            System.out.println("Author: " + book.getAuthor());
            System.out.println("Year: " + book.getYear());
            System.out.println("ISBN: " + book.getIsbn());

            // Display availability
            if (book.isAvailable()) {
                System.out.println("Status: Available");
            } else {
                System.out.println("Status: Borrowed");
            }

            System.out.println("------------------------------");
        }
    }

    private static void searchBooks(LibraryService libraryService, Scanner scanner) {

        System.out.println("\n========== SEARCH FOR A BOOK ==========");

        // Ask the user for a title
        System.out.print("Enter book title to search: ");
        String title = scanner.nextLine();

        // Search for matching books using LibraryService
        List<Book> results = libraryService.searchBooksByTitle(title);

        // Check whether any books were found
        if (results.isEmpty()) {
            System.out.println("No books found matching: " + title);
            return;
        }

        // Display the matching books
        System.out.println("\n========== SEARCH RESULTS ==========");

        for (Book book : results) {

            System.out.println("\nTitle: " + book.getTitle());
            System.out.println("Author: " + book.getAuthor());
            System.out.println("Year: " + book.getYear());
            System.out.println("ISBN: " + book.getIsbn());

            if (book.isAvailable()) {
                System.out.println("Status: Available");
            } else {
                System.out.println("Status: Borrowed");
            }

            System.out.println("------------------------------");
        }

        System.out.println("Total matching books: " + results.size());
    }

    private static void removeBook(Scanner scanner, LibraryService libraryService) {

        System.out.print("Enter ISBN of the book to remove: ");
        String isbn = scanner.nextLine();

        try {
            boolean removed = libraryService.removeBook(isbn);

            if (removed) {
                System.out.println("Book removed successfully!");
            }

        } catch (BookNotFoundException e) {
            System.out.println("Error: " + e.getMessage());

        } catch (IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void registerMember(
        Scanner scanner,
        LibraryService libraryService) {

        System.out.println("\n========== REGISTER A MEMBER ==========");

        // Collect member information
        System.out.print("Enter member name: ");
        String name = scanner.nextLine();

        System.out.print("Enter member ID: ");
        String memberId = scanner.nextLine();

        System.out.print("Enter email address: ");
        String email = scanner.nextLine();

        // Create a Member object
        Member member = new Member(name, memberId, email);

        // Register the member
        try {
            libraryService.registerMember(member);
            System.out.println("Member registered successfully!");

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void listMembers(LibraryService libraryService) {

        System.out.println("\n========== ALL REGISTERED MEMBERS ==========");

        // Retrieve all registered members
        List<Member> members = libraryService.listMembers();

        // Check whether any members exist
        if (members.isEmpty()) {
            System.out.println("No members registered yet.");
            return;
        }

        // Display each member
        for (Member member : members) {

            System.out.println("\nName: " + member.getName());
            System.out.println("Member ID: " + member.getMemberId());
            System.out.println("Email: " + member.getEmail());

            // Display the number of borrowed books
            System.out.println(
                "Books Borrowed: " + member.getBorrowedBooks().size()
            );

            System.out.println("------------------------------");
        }

        System.out.println("Total registered members: " + members.size());
    }

    private static void borrowBook(
        Scanner scanner,
        LibraryService libraryService) {

        System.out.println("\n========== BORROW A BOOK ==========");

        // Ask for the member ID
        System.out.print("Enter member ID: ");
        String memberId = scanner.nextLine();

        // Ask for the book ISBN
        System.out.print("Enter book ISBN: ");
        String isbn = scanner.nextLine();

        // Attempt to borrow the book
        try {
            libraryService.borrowBook(memberId, isbn);

            System.out.println("Book borrowed successfully!");

        } catch (BorrowLimitExceededException e) {

            System.out.println("Borrowing limit reached: " + e.getMessage());

        } catch (BookNotFoundException e) {

            System.out.println("Error: " + e.getMessage());

        } catch (BookNotAvailableException  e) {

            System.out.println("Error: " + e.getMessage());
        }
        
        catch (IllegalArgumentException e) {

            if (e.getMessage().equals("Member not found!")) {
                System.out.println(
                    "Member not found! Register as a member to borrow"
                );
            } else {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void returnBook(
        Scanner scanner,
        LibraryService libraryService) {

        System.out.println("\n========== RETURN A BOOK ==========");

        // Ask for the member ID
        System.out.print("Enter member ID: ");
        String memberId = scanner.nextLine();

        // Ask for the book ISBN
        System.out.print("Enter book ISBN: ");
        String isbn = scanner.nextLine();

        // Attempt to return the book
        try {
            libraryService.returnBook(memberId, isbn);

            System.out.println("Book returned successfully!");

        } catch (BookNotFoundException  e) {

            System.out.println("Error: " + e.getMessage());

        } catch (IllegalStateException e) {

            System.out.println("Error: " + e.getMessage());
        }
        catch (IllegalArgumentException e) {

            if (e.getMessage().equals("Member not found!")) {
                System.out.println(
                    "Member not found! Register as a member to return."
                );
            } else {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void viewAvailableBooks(LibraryService libraryService) {

        System.out.println("\n========== AVAILABLE BOOKS ==========");

        // Retrieve all available books
        List<Book> availableBooks = libraryService.getAvailableBooks();

        // Check whether any available books exist
        if (availableBooks.isEmpty()) {
            System.out.println("No books are currently available.");
            return;
        }

        // Display available books
        for (Book book : availableBooks) {

            System.out.println("\nTitle: " + book.getTitle());
            System.out.println("Author: " + book.getAuthor());
            System.out.println("Year: " + book.getYear());
            System.out.println("ISBN: " + book.getIsbn());
            System.out.println("Status: Available");

            System.out.println("------------------------------");
        }

        System.out.println("Total available books: " + availableBooks.size());
    }

    private static void viewBorrowedBooks(LibraryService libraryService) {

        System.out.println("\n========== BORROWED BOOKS ==========");

        // Retrieve all borrowed books
        List<Book> borrowedBooks = libraryService.getBorrowedBooks();

        // Check whether any borrowed books exist
        if (borrowedBooks.isEmpty()) {
            System.out.println("No books are currently borrowed.");
            return;
        }

        // Display borrowed books
        for (Book book : borrowedBooks) {

            System.out.println("\nTitle: " + book.getTitle());
            System.out.println("Author: " + book.getAuthor());
            System.out.println("Year: " + book.getYear());
            System.out.println("ISBN: " + book.getIsbn());
            System.out.println("Status: Borrowed");

            System.out.println("------------------------------");
        }

        System.out.println("Total borrowed books: " + borrowedBooks.size());
    }

    public static void main(String[] args) {

        // Create Scanner object
        Scanner scanner = new Scanner(System.in);

        // Create LibraryService object
        LibraryService libraryService = new LibraryService();

        // Control the menu loop
        boolean running = true;

        System.out.println("=================================");
        System.out.println("    LIBRARY MANAGEMENT SYSTEM");
        System.out.println("=================================");

        while (running) {

            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("1. Add a book");
            System.out.println("2. List all books");
            System.out.println("3. Search for a book");
            System.out.println("4. Remove a book");
            System.out.println("5. Register a member");
            System.out.println("6. List all members");
            System.out.println("7. Borrow a book");
            System.out.println("8. Return a book");
            System.out.println("9. View available books");
            System.out.println("10. View borrowed books");
            System.out.println("11. Generate library report");
            System.out.println("12. Exit");

            System.out.print("\nEnter your choice: ");

            //int choice = scanner.nextInt();
            //scanner.nextLine();

            int choice;

            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number.");
                continue;
            }

            switch (choice) {

                case 1:
                    addBook(scanner, libraryService);
                    break;

                case 2:
                    listBooks(libraryService);
                    break;

                case 3:
                    searchBooks(libraryService, scanner);
                    break;

                case 4:
                    removeBook(scanner, libraryService);
                    break;

                case 5:
                    registerMember(scanner, libraryService);
                    break;

                case 6:
                    listMembers(libraryService);
                    break;

                case 7:
                    borrowBook(scanner, libraryService);
                    break;

                case 8:
                    returnBook(scanner, libraryService);
                    break;

                case 9:
                    viewAvailableBooks(libraryService);
                    break;

                case 10:
                    viewBorrowedBooks(libraryService);
                    break;

                case 11:
                    libraryService.generateLibraryReport();
                    break;

                case 12:
                    running = false;
                    System.out.println("Thank you for using the Library Management System!");
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
                    
            }
        }

        scanner.close();
    }
}
