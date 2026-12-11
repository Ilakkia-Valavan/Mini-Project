# Library Management System

A full-stack Library Management System built using **Java, Spring Boot, PostgreSQL and React**. The application allows administrators to manage books and members, process book borrowing and returns, and monitor library activity through a dashboard.

## Features

### Book Management
- Add new books with title, author, publication year and ISBN.
- View all registered books.
- Search books by title, author or ISBN.
- Delete books.
- Track book availability.
- Prevent unavailable books from being borrowed.

### Member Management
- Register new library members.
- View all registered members.
- Retrieve individual member details.
- Delete registered members.

### Borrowing and Returning Books
- Allow members to borrow available books.
- Process book returns.
- Track currently borrowed books.
- Enforce a maximum borrowing limit of three books per member.
- Prevent multiple members from borrowing the same book simultaneously.

### Dashboard and Reports
- Total number of books.
- Number of available books.
- Number of borrowed books.
- Total registered members.
- Members with borrowed books.
- Members without borrowed books.

### Backend Features
- RESTful API architecture.
- Spring Boot dependency injection.
- Data Access Object (DAO) pattern.
- Service layer for business logic.
- PostgreSQL database integration using JDBC and DataSource.
- Request validation using Jakarta Validation.
- Centralised exception handling using `@RestControllerAdvice` and `@ExceptionHandler`.
- HTTP responses managed using `ResponseEntity`.

### Frontend Features
- React-based dashboard.
- Book and member management forms.
- Search functionality.
- Borrow and return operations.
- Dashboard statistics.
- Success and error messages.
- Responsive layout.

---

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming |
| Spring Boot 3.5.7 | Backend framework |
| Spring Web | REST API development |
| Spring JDBC | Database connectivity |
| PostgreSQL | Relational database |
| Maven | Dependency management and build automation |
| Jakarta Validation | Request validation |
| JUnit 5 | Unit testing |
| React | Frontend development |
| JavaScript | Frontend logic |
| HTML5 | Frontend structure |
| CSS3 | Frontend styling |
| Vite | Frontend development server |

---

## Project Structure

```text
LibraryManagementSystem/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/library/
│   │   │       │
│   │   │       ├── LibraryApplication.java
│   │   │       │
│   │   │       ├── controller/
│   │   │       │   ├── BookController.java
│   │   │       │   ├── MemberController.java
│   │   │       │   └── ReportController.java
│   │   │       │
│   │   │       ├── dao/
│   │   │       │   ├── BookDAO.java
│   │   │       │   ├── BorrowDAO.java
│   │   │       │   ├── MemberDAO.java
│   │   │       │   └── ReportDAO.java
│   │   │       │
│   │   │       ├── exception/
│   │   │       │   ├── BookNotAvailableException.java
│   │   │       │   ├── BookNotFoundException.java
│   │   │       │   ├── BorrowLimitExceededException.java
│   │   │       │   └── GlobalExceptionHandler.java
│   │   │       │
│   │   │       ├── model/
│   │   │       │   ├── Book.java
│   │   │       │   ├── BorrowedBook.java
│   │   │       │   └── Member.java
│   │   │       │
│   │   │       └── service/
│   │   │           └── LibraryService.java
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│       └── java/
│           └── com/library/
│
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── App.jsx
│   │   ├── App.css
│   │   ├── index.css
│   │   └── main.jsx
│   │
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
│
├── pom.xml
└── README.md
```

---

## Application Architecture

The backend follows a layered architecture to separate responsibilities.

```text
          React Frontend
                 |
                 | HTTP Requests
                 v
          Spring Boot REST API
                 |
                 v
             Controller
                 |
                 v
              Service
                 |
                 v
                DAO
                 |
                 v
             PostgreSQL
```

**Controller Layer**

Handles incoming HTTP requests and returns appropriate HTTP responses.

**Service Layer**

Contains the application's business logic, including borrowing limits, book availability and member operations.

**DAO Layer**

Handles database operations using JDBC and SQL queries.

**Model Layer**

Contains the application's data models, including Book, Member and BorrowedBook.

**Exception Layer**

Contains custom exceptions and centralised exception handling.

---

## Database Design

The application uses PostgreSQL with three main tables.

### 1. Books

Stores information about registered books.

| Column | Description |
|---|---|
| isbn | Unique book identifier |
| title | Book title |
| author | Book author |
| year | Publication year |
| available | Book availability status |

### 2. Members

Stores registered library members.

| Column | Description |
|---|---|
| member_id | Unique member identifier |
| name | Member name |
| email | Member email address |

### 3. Borrowed Books

Tracks currently borrowed books.

| Column | Description |
|---|---|
| member_id | Reference to the borrowing member |
| isbn | Reference to the borrowed book |
| borrowed_at | Borrowing timestamp |

The borrowing records reference the Members and Books tables through foreign keys.

---

## Getting Started

Follow these instructions to run the application locally.

### Prerequisites

Install the following:

- Java Development Kit (JDK) 21
- Apache Maven
- PostgreSQL
- Node.js and npm
- Visual Studio Code (recommended)

### 1. Clone the Repository

```bash
git clone YOUR_REPOSITORY_URL
```

Navigate to the project directory:

```bash
cd Mini-Project
```

### 2. Configure PostgreSQL

Create a PostgreSQL database:

```sql
CREATE DATABASE library_db;
```

Ensure the required tables exist in the database before starting the application.

### 3. Configure Database Credentials

Open:

```text
src/main/resources/application.properties
```

Configure the database connection:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/library_db
spring.datasource.username=postgres
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=org.postgresql.Driver

server.port=8081
```

Set your PostgreSQL password as an environment variable.

**Windows PowerShell:**

```powershell
$env:DB_PASSWORD = "YOUR_POSTGRES_PASSWORD"
```

Do not commit database passwords or other sensitive credentials to GitHub.

### 4. Run the Spring Boot Backend

From the project root directory:

```bash
mvn clean install
```

Start the backend:

```bash
mvn spring-boot:run
```

The backend will run at:

```text
http://localhost:8081
```

### 5. Configure the React Frontend

Open another terminal and navigate to the frontend directory:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Start the React development server:

```bash
npm run dev
```

The frontend will run at:

```text
http://localhost:5173
```

The Vite development server proxies `/api` requests to the Spring Boot backend running on port 8081.

---

## REST API Endpoints

All endpoints use the `/api` base path.

### Book Endpoints

| HTTP Method | Endpoint | Description |
|---|---|---|
| GET | `/api/books` | Retrieve all books |
| GET | `/api/books/{isbn}` | Retrieve a book by ISBN |
| GET | `/api/books/search?title=Java` | Search books by title |
| POST | `/api/books` | Add a new book |
| DELETE | `/api/books/{isbn}` | Delete a book |

### Member Endpoints

| HTTP Method | Endpoint | Description |
|---|---|---|
| GET | `/api/members` | Retrieve all members |
| GET | `/api/members/{memberId}` | Retrieve a member by ID |
| POST | `/api/members` | Register a new member |
| DELETE | `/api/members/{memberId}` | Delete a member |
| GET | `/api/members/{memberId}/borrowed-books` | Retrieve a member's borrowed books |

### Borrowing and Returning Endpoints

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/api/members/{memberId}/borrow/{isbn}` | Borrow a book |
| POST | `/api/members/{memberId}/return/{isbn}` | Return a book |

### Report Endpoints

| HTTP Method | Endpoint | Description |
|---|---|---|
| GET | `/api/reports` | Retrieve library statistics |

---

## Sample API Requests

### Add a Book

**POST** `/api/books`

```json
{
  "title": "Effective Java",
  "author": "Joshua Bloch",
  "year": 2018,
  "isbn": "9780134685991"
}
```

### Register a Member

**POST** `/api/members`

```json
{
  "name": "John Smith",
  "memberId": "M001",
  "email": "john@example.com"
}
```

### Borrow a Book

**POST**

```text
/api/members/M001/borrow/9780134685991
```

### Return a Book

**POST**

```text
/api/members/M001/return/9780134685991
```

---

## Testing

The backend uses JUnit 5 and Mockito for unit testing.

Run all backend tests using:

```bash
mvn test
```

The test suite covers:

- Book DAO operations.
- Member DAO operations.
- Borrowing DAO operations.
- Report DAO operations.
- Book model functionality.
- Member model functionality.
- Library service business logic.
- Borrowing restrictions and exception scenarios.

The backend test suite has successfully passed **72 tests** during development.

---

## Future Improvements

Potential future enhancements include:

- User authentication and role-based access control.
- Pagination for book and member listings.
- Advanced search and filtering.
- Borrowing history and due dates.
- Book return deadlines and overdue notifications.
- Automated integration testing.
- Deployment to a cloud hosting platform.

---

## Author

Developed as a Java full-stack development project to practise object-oriented programming, database management, REST API development, backend architecture, unit testing and frontend integration.
