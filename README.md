# Library Management System

A Library Management System built using Java, Spring Boot, JDBC, and PostgreSQL. The application provides REST APIs for managing books, library members, borrowing and returning books, and generating library reports.

## Technologies Used

- Java 21
- Spring Boot 3.5.7
- Maven
- PostgreSQL
- JDBC
- REST API
- Jakarta Validation
- JUnit 5 and Mockito
- Postman

## Features

- Add, list, search, and remove books.
- Register, list, retrieve, and remove members.
- Borrow and return books.
- Enforce a maximum borrowing limit of three books per member.
- View borrowed book counts.
- Generate library summary reports.
- Validate incoming request data.
- Handle application exceptions globally.

## API Endpoints

### Books — `/api/books`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/books` | List all books |
| GET | `/api/books/{isbn}` | Get a book by ISBN |
| GET | `/api/books/search?title=Java` | Search books by title |
| POST | `/api/books` | Add a book |
| DELETE | `/api/books/{isbn}` | Remove a book |

### Members — `/api/members`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/members` | List all members |
| GET | `/api/members/{memberId}` | Get member details |
| POST | `/api/members` | Register a member |
| DELETE | `/api/members/{memberId}` | Remove a member |
| GET | `/api/members/{memberId}/borrowed-books` | Get borrowed book count |
| POST | `/api/members/{memberId}/borrow/{isbn}` | Borrow a book |
| POST | `/api/members/{memberId}/return/{isbn}` | Return a book |

### Reports — `/api/reports`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/reports` | Generate library summary |

## Database Configuration

Create a PostgreSQL database named `library_db`.

Configure the database connection in `application.properties` and provide your PostgreSQL password through the `DB_PASSWORD` environment variable.

## Running the Application

Set your database password in PowerShell:

```powershell
$env:DB_PASSWORD = "YOUR_POSTGRES_PASSWORD"
```

Start the application:

```powershell
mvn spring-boot:run
```

The application runs at:

`http://localhost:8081`

## Running Tests

Run the automated test suite:

```powershell
mvn clean test
```

Latest test result: **72 tests passed, 0 failures, 0 errors.**
