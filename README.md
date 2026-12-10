# Mini Library Console Project Report

## 1. Project Overview

The Mini Library Console Project is a Java-based console application
designed to manage library operations, including book management, member
registration, borrowing and returning books, and generating library
reports.

The application uses **Java, JDBC (Java Database Connectivity), Maven,
and PostgreSQL** to manage and store library information.

## 2. Database Configuration

The project uses a locally hosted PostgreSQL database named
**`library_db`**.

The Java application connects to PostgreSQL through
`DatabaseConnection.java` using JDBC.

  Configuration       Value
  ------------------- ------------------------
  Database            PostgreSQL
  Host                `localhost`
  Port                `5432`
  Database name       `library_db`
  Connection method   JDBC
  Database driver     PostgreSQL JDBC Driver

The database connection is established using Java's
`DriverManager.getConnection()` method. Database credentials are
retrieved through environment variables rather than being hardcoded into
the source code.

## 3. Database Structure

The `library_db` database contains three main tables:

1.  `books`
2.  `members`
3.  `borrowed_books`

### 3.1 Books Table

The `books` table stores information about books available in the
library.

  Column        Data type        Constraints
  ------------- ---------------- ------------------------
  `isbn`        `VARCHAR(20)`    Primary key, NOT NULL
  `title`       `VARCHAR(255)`   NOT NULL
  `author`      `VARCHAR(255)`   NOT NULL
  `year`        `INTEGER`        NOT NULL
  `available`   `BOOLEAN`        NOT NULL, DEFAULT TRUE

**Constraints:**

-   ISBN uniquely identifies each book.
-   Title, author, and year are mandatory.
-   The year must be greater than zero.
-   Availability indicates whether a book can be borrowed.
-   Availability defaults to `TRUE`.

### 3.2 Members Table

The `members` table stores information about registered library members.

  Column        Data type        Constraints
  ------------- ---------------- -----------------------
  `member_id`   `VARCHAR(20)`    Primary key, NOT NULL
  `name`        `VARCHAR(255)`   NOT NULL
  `email`       `VARCHAR(255)`   NOT NULL

**Constraints:**

-   Member ID uniquely identifies each member.
-   Name and email are mandatory fields.

### 3.3 Borrowed Books Table

The `borrowed_books` table stores information about books currently
borrowed by library members.

  ----------------------------------------------------------------------------
  Column                  Data type                    Constraints
  ----------------------- ---------------------------- -----------------------
  `member_id`             `VARCHAR(20)`                NOT NULL, foreign key

  `isbn`                  `VARCHAR(20)`                NOT NULL, foreign key

  `borrowed_at`           `TIMESTAMP WITH TIME ZONE`   DEFAULT
                                                       CURRENT_TIMESTAMP
  ----------------------------------------------------------------------------

**Constraints:**

-   The combination of `member_id` and `isbn` forms the composite
    primary key.
-   `member_id` references the `members` table.
-   `isbn` references the `books` table.
-   ISBN also has a UNIQUE constraint, ensuring that a book cannot be
    borrowed by multiple members simultaneously.
-   `borrowed_at` automatically records the borrowing timestamp.

### 3.4 Database Relationships

-   One member can have multiple active borrowing records.
-   One book can have only one active borrowing record.
-   The `borrowed_books` table connects members with their borrowed
    books.

When a book is borrowed, a record is inserted into `borrowed_books`, and
its availability in `books` is updated to `FALSE`.

When a book is returned, its borrowing record is deleted, and its
availability is updated to `TRUE`.

**Note:** The current design stores active borrowing records only. Since
a record is deleted when a book is returned, the database does not
maintain a complete borrowing history.

## 4. Application Architecture

The project follows a layered architecture to separate application
responsibilities.

  -----------------------------------------------------------------------
  Component                           Responsibility
  ----------------------------------- -----------------------------------
  `Main.java`                         Handles the console interface and
                                      user input.

  `LibraryService.java`               Implements business logic and
                                      coordinates operations.

  `BookDAO.java`                      Handles database operations related
                                      to books.

  `MemberDAO.java`                    Handles database operations related
                                      to members.

  `BorrowDAO.java`                    Handles borrowing and returning
                                      operations.

  `ReportDAO.java`                    Retrieves library statistics and
                                      reports.

  `DatabaseConnection.java`           Establishes PostgreSQL connections
                                      using JDBC.

  Model classes                       Represent books, members, and
                                      borrowed-book records.

  Exception classes                   Handle application-specific errors.
  -----------------------------------------------------------------------

**Application execution flow:**

`Main.java` → `LibraryService.java` → DAO classes →
`DatabaseConnection.java` → PostgreSQL

## 5. Main Application Features

The application provides the following functionality:

1.  Add new books to the library.
2.  Display all registered books.
3.  Search for books by title.
4.  Remove books from the library.
5.  Register new library members.
6.  Display all registered members.
7.  Borrow books.
8.  Return borrowed books.
9.  Display available books.
10. Display borrowed books.
11. Generate library summary reports.
12. Exit the application.

The application also enforces a borrowing limit of three books per
member.

Custom exceptions handle situations such as unavailable books, books
that cannot be found, and members exceeding their borrowing limit.

## 6. Technologies Used

  Technology       Purpose
  ---------------- -------------------------------------------
  Java 21          Application development
  Maven            Project and dependency management
  PostgreSQL       Relational database management
  JDBC             Communication between Java and PostgreSQL
  JUnit 5          Automated testing
  SQL              Database creation, queries, and reporting
  VS Code          Development environment
  Git and GitHub   Version control and project hosting

## 7. Testing and Verification

The application was tested using JUnit 5.

A total of **73 automated tests** were executed successfully.

  Test category                 Tests
  -------------------------- --------
  `BookDAOTest`                     6
  `BorrowDAOTest`                  18
  `MemberDAOTest`                   6
  `ReportDAOTest`                   4
  `DatabaseConnectionTest`          1
  `BookTest`                        3
  `MemberTest`                      7
  `LibraryServiceTest`             28
  **Total**                    **73**

**Test results:**

-   Tests run: 73
-   Failures: 0
-   Errors: 0
-   Skipped: 0
-   Build status: **SUCCESS**

The tests verified database connectivity, book management, member
management, borrowing and returning operations, reporting functionality,
and application business logic.

## 8. GitHub Repository and Project Setup

The project has been uploaded to GitHub so that other developers can
access the source code, clone the repository, configure their own
database, and run the application locally.

The following instructions explain how to set up and run the project on
another computer.

### 8.1 Prerequisites

Before running the project, install the following:

  Software       Requirement
  -------------- ----------------------------------
  Java JDK       Version 21
  Apache Maven   Installed and available on PATH
  PostgreSQL     Installed and running
  Git            Required to clone the repository

Verify the installations using PowerShell or a terminal:

``` powershell
java -version
mvn -version
git --version
psql --version
```

### 8.2 Clone the GitHub Repository

Open PowerShell or a terminal and navigate to the directory where you
want to store the project.

Run:

``` powershell
git clone <YOUR_GITHUB_REPOSITORY_URL>
```

Navigate into the cloned project directory:

``` powershell
cd <YOUR_PROJECT_FOLDER>
```

Replace the placeholders with the actual GitHub repository URL and
project folder name.

### 8.3 Create the PostgreSQL Database

Make sure PostgreSQL is running.

Open the PostgreSQL shell from PowerShell:

``` powershell
psql -U postgres -d postgres -h localhost
```

Enter the PostgreSQL password when prompted.

Create the database:

``` sql
CREATE DATABASE library_db;
```

Connect to the newly created database:

``` sql
\c library_db
```

### 8.4 Create the Database Tables

The repository includes a `schema.sql` file containing the SQL
statements required to create the three database tables.

If the file is located at `resources/schema.sql`, run the
following command from the project root in PowerShell:

``` powershell
psql -U postgres -d library_db -h localhost -f resources/schema.sql
```

The script creates:

-   `books`
-   `members`
-   `borrowed_books`

Verify that all three tables have been created:

``` powershell
psql -U postgres -d library_db -h localhost
```

Then, inside the PostgreSQL shell, run:

``` sql
\dt
```

Exit PostgreSQL:

``` sql
\q
```

### 8.5 Configure the Database Password

The application retrieves the PostgreSQL password from the `DB_PASSWORD`
environment variable.

In PowerShell, configure it using:

``` powershell
$env:DB_PASSWORD = "YOUR_POSTGRES_PASSWORD"
```

Replace `YOUR_POSTGRES_PASSWORD` with the password for the PostgreSQL
account configured in `DatabaseConnection.java`.

This sets the environment variable for the current PowerShell session.
If a new terminal is opened, configure it again.

Do not commit database passwords or other secrets to GitHub.

### 8.6 Build the Maven Project

Navigate to the project root directory containing `pom.xml`.

Run:

``` powershell
mvn clean install
```

This command:

-   Cleans previous build files.
-   Compiles the Java source code.
-   Downloads required Maven dependencies.
-   Compiles the test classes.
-   Executes automated tests.
-   Packages the application.

### 8.7 Run the Automated Tests

To execute the project's automated test suite:

``` powershell
mvn test
```

The tests verify the application's database operations, business logic,
and other implemented functionality.

The PostgreSQL server and database must be available, and the
`DB_PASSWORD` environment variable must be configured for
database-backed tests.

### 8.8 Run the Application

To launch the Mini Library Console Application, execute:

``` powershell
mvn exec:java "-Dexec.mainClass=com.library.Main"
```

The application will display the library management menu in the
terminal.

Users can then select the available operations, including adding books,
registering members, borrowing and returning books, searching for books,
and generating reports.

**Important:** The Maven Exec Plugin must be configured in `pom.xml` for
this command to work. The project must also include the PostgreSQL JDBC
dependency.

## 9. Important Notes for Developers

-   The PostgreSQL database is hosted locally by default.
-   Each developer must create their own `library_db` database.
-   The database password must be configured through the `DB_PASSWORD`
    environment variable.
-   The database itself is not included in the GitHub repository;
    `schema.sql` provides the instructions to create its tables.
-   The `target/` directory contains generated Maven build files and
    should not be committed.
-   Database credentials and other secrets must never be uploaded to
    GitHub.
-   The project requires a running PostgreSQL server before the
    application can connect successfully.
-   The setup instructions assume the PostgreSQL account is named
    `postgres`; adjust the commands if a different account is used.

## 10. Conclusion

The Mini Library Console Project demonstrates the implementation of a
Java-based library management system integrated with PostgreSQL using
JDBC.

The project applies object-oriented programming, layered architecture,
database connectivity, SQL queries, exception handling, Maven dependency
management, and automated testing.

The application successfully completed 73 automated tests with zero
failures, errors, or skipped tests.

By uploading the project to GitHub and providing database setup and
execution instructions, the project can be cloned, configured, and
executed by other developers on their own computers.
