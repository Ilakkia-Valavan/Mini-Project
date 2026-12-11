
import { useEffect, useState } from 'react';
import './App.css';

function App() {

    const [books, setBooks] = useState([]);
    const [report, setReport] = useState({});
    const [searchTerm, setSearchTerm] = useState('');

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [successMessage, setSuccessMessage] = useState('');

    // Add book form state
    const [newBook, setNewBook] = useState({
        title: '',
        author: '',
        year: '',
        isbn: ''
    });

    const [members, setMembers] = useState([]);

    const [newMember, setNewMember] = useState({
        name: '',
        memberId: '',
        email: ''
    });

    const [borrowDetails, setBorrowDetails] = useState({
        memberId: '',
        isbn: ''
    });

    useEffect(() => {
        fetchBooks();
        fetchReport();
        fetchMembers();
    }, []);

    // Retrieve all books
    async function fetchBooks() {
        try {
            setLoading(true);
            setError('');

            const response = await fetch('/api/books');

            if (!response.ok) {
                throw new Error('Failed to load books');
            }

            const data = await response.json();
            setBooks(data);

        } catch (error) {
            setError(error.message);
        } finally {
            setLoading(false);
        }
    }

    // Retrieve library statistics
    async function fetchReport() {
        try {
            const response = await fetch('/api/reports');

            if (!response.ok) {
                throw new Error('Failed to load report');
            }

            const data = await response.json();
            setReport(data);

        } catch (error) {
            console.error(error.message);
        }
    }

    // Fetch all members
    async function fetchMembers() {
        try {
            const response = await fetch('/api/members');

            if (!response.ok) {
                throw new Error('Failed to fetch members');
            }

            const data = await response.json();
            setMembers(data);

        } catch (error) {
            setError(error.message);
        }
    }

    function handleMemberInputChange(event) {
        const { name, value } = event.target;

        setNewMember({
            ...newMember,
            [name]: value
        });
    }

    async function handleRegisterMember(event) {
        event.preventDefault();

        setError('');
        setSuccessMessage('');

        try {
            const response = await fetch('/api/members', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(newMember)
            });

            if (!response.ok) {
                const message = await response.text();
                throw new Error(message || 'Failed to register member');
            }

            setSuccessMessage('Member registered successfully!');

            setNewMember({
                name: '',
                memberId: '',
                email: ''
            });

            await fetchMembers();
            await fetchReport();

        } catch (error) {
            setError(error.message);
        }
    }

    // Delete a member
    async function handleDeleteMember(memberId) {

        const confirmed = window.confirm(
            `Are you sure you want to delete member ${memberId}?`
        );

        if (!confirmed) {
            return;
        }

        setError('');
        setSuccessMessage('');

        try {
            const response = await fetch(
                `/api/members/${encodeURIComponent(memberId)}`,
                {
                    method: 'DELETE'
                }
            );

            if (!response.ok) {
                const message = await response.text();
                throw new Error(message || 'Failed to delete member');
            }

            setSuccessMessage('Member deleted successfully!');

            await fetchMembers();
            await fetchReport();

        } catch (error) {
            setError(error.message);
        }
    }

    // Update form fields
    function handleInputChange(event) {
        const { name, value } = event.target;

        setNewBook({
            ...newBook,
            [name]: value
        });
    }

    function handleBorrowInputChange(event) {
        const { name, value } = event.target;

        setBorrowDetails({
            ...borrowDetails,
            [name]: value
        });
    }

    async function handleBorrowReturn(event, action) {
        event.preventDefault();

        setError('');
        setSuccessMessage('');

        const { memberId, isbn } = borrowDetails;

        if (!memberId.trim() || !isbn.trim()) {
            setError('Please enter both Member ID and ISBN.');
            return;
        }

        const endpoint =
            action === 'borrow'
                ? `/api/members/${encodeURIComponent(memberId)}/borrow/${encodeURIComponent(isbn)}`
                : `/api/members/${encodeURIComponent(memberId)}/return/${encodeURIComponent(isbn)}`;

        try {
            const response = await fetch(endpoint, {
                method: 'POST'
            });

            if (!response.ok) {
                const message = await response.text();
                throw new Error(message || `Failed to ${action} book`);
            }

            const message = await response.text();

            setSuccessMessage(
                message || `Book ${action} operation successful!`
            );

            setBorrowDetails({
                memberId: '',
                isbn: ''
            });

            await fetchBooks();
            await fetchMembers();
            await fetchReport();

        } catch (error) {
            setError(error.message);
        }
    }

    // Add a new book
    async function handleAddBook(event) {
        event.preventDefault();

        setError('');
        setSuccessMessage('');

        try {
            const response = await fetch('/api/books', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    ...newBook,
                    year: Number(newBook.year)
                })
            });

            if (!response.ok) {
                const message = await response.text();
                throw new Error(message || 'Failed to add book');
            }

            setSuccessMessage('Book added successfully!');

            setNewBook({
                title: '',
                author: '',
                year: '',
                isbn: ''
            });

            await fetchBooks();
            await fetchReport();

        } catch (error) {
            setError(error.message);
        }
    }


    // Delete a book
    async function handleDeleteBook(isbn) {

        const confirmed = window.confirm(
            `Are you sure you want to delete book ${isbn}?`
        );

        if (!confirmed) {
            return;
        }

        setError('');
        setSuccessMessage('');

        try {
            const response = await fetch(`/api/books/${encodeURIComponent(isbn)}`, {
                method: 'DELETE'
            });

            if (!response.ok) {
                const message = await response.text();
                throw new Error(message || 'Failed to delete book');
            }

            setSuccessMessage('Book deleted successfully!');

            await fetchBooks();
            await fetchReport();

        } catch (error) {
            setError(error.message);
        }
    }


    // Filter books by title, author or ISBN
    const filteredBooks = books.filter((book) =>
        book.title.toLowerCase().includes(searchTerm.toLowerCase()) ||
        book.author.toLowerCase().includes(searchTerm.toLowerCase()) ||
        book.isbn.toLowerCase().includes(searchTerm.toLowerCase())
    );

    return (
        <div className="app-container">

            {/* Header */}
            <header className="app-header">
                <h1>Library Management System</h1>
                <p>Library Admin Dashboard</p>
            </header>

            {/* Dashboard Statistics */}
            <section className="dashboard">

                <div className="stat-card">
                    <h3>Total Books</h3>
                    <p>{report.total_books ?? 0}</p>
                </div>

                <div className="stat-card">
                    <h3>Available Books</h3>
                    <p>{report.available_books ?? 0}</p>
                </div>

                <div className="stat-card">
                    <h3>Borrowed Books</h3>
                    <p>{report.borrowed_books ?? 0}</p>
                </div>

                <div className="stat-card">
                    <h3>Total Members</h3>
                    <p>{report.total_members ?? 0}</p>
                </div>

                <div className="stat-card">
                    <h3>Members With Borrowed Books</h3>
                    <p>{report.members_with_borrowed_books ?? 0}</p>
                </div>

                <div className="stat-card">
                    <h3>Members Without Borrowed Books</h3>
                    <p>{report.members_without_borrowed_books ?? 0}</p>
                </div>

            </section>

            {/* Add Book Section */}
            <section className="section">

                <h2>Add New Book</h2>

                <form onSubmit={handleAddBook}>

                    <input
                        type="text"
                        name="title"
                        placeholder="Book Title"
                        value={newBook.title}
                        onChange={handleInputChange}
                        required
                    />

                    <input
                        type="text"
                        name="author"
                        placeholder="Author"
                        value={newBook.author}
                        onChange={handleInputChange}
                        required
                    />

                    <input
                        type="number"
                        name="year"
                        placeholder="Publication Year"
                        value={newBook.year}
                        onChange={handleInputChange}
                        min="1"
                        required
                    />

                    <input
                        type="text"
                        name="isbn"
                        placeholder="ISBN"
                        value={newBook.isbn}
                        onChange={handleInputChange}
                        required
                    />

                    <button type="submit">
                        Add Book
                    </button>

                </form>

                {successMessage && (
                    <p className="success-message">{successMessage}</p>
                )}

                {error && (
                    <p className="error-message">{error}</p>
                )}

            </section>

            {/* Register New Member */}
            <section className="section">
                <h2>Register New Member</h2>

                <form onSubmit={handleRegisterMember}>
                    <input
                        type="text"
                        name="name"
                        placeholder="Member Name"
                        value={newMember.name}
                        onChange={handleMemberInputChange}
                        required
                    />

                    <input
                        type="text"
                        name="memberId"
                        placeholder="Member ID"
                        value={newMember.memberId}
                        onChange={handleMemberInputChange}
                        required
                    />

                    <input
                        type="email"
                        name="email"
                        placeholder="Email Address"
                        value={newMember.email}
                        onChange={handleMemberInputChange}
                        required
                    />

                    <button type="submit">
                        Register Member
                    </button>
                </form>
            </section>

            {/* Borrow and Return Books */}
            <section className="section">
                <h2>Borrow / Return Books</h2>

                <form onSubmit={(event) => handleBorrowReturn(event, 'borrow')}>
                    <input
                        type="text"
                        name="memberId"
                        placeholder="Member ID"
                        value={borrowDetails.memberId}
                        onChange={handleBorrowInputChange}
                        required
                    />

                    <input
                        type="text"
                        name="isbn"
                        placeholder="Book ISBN"
                        value={borrowDetails.isbn}
                        onChange={handleBorrowInputChange}
                        required
                    />

                    <button type="submit">
                        Borrow Book
                    </button>

                    <button
                        type="button"
                        onClick={(event) => {
                            const formEvent = {
                                preventDefault: () => {}
                            };

                            handleBorrowReturn(formEvent, 'return');
                        }}
                    >
                        Return Book
                    </button>
                </form>
            </section>

            {/* Books Section */}
            <section className="section">
                <div className="section-header">
                    <h2>Books</h2>

                    <button onClick={() => {
                        fetchBooks();
                        fetchReport();
                    }}>
                        Refresh
                    </button>
                </div>

                {/* Search */}
                <input
                    type="text"
                    placeholder="Search by title, author or ISBN..."
                    value={searchTerm}
                    onChange={(e) => setSearchTerm(e.target.value)}
                />

                {loading && <p>Loading books...</p>}

                {!loading && !error && filteredBooks.length === 0 && (
                    <p>No matching books found.</p>
                )}

                {/* Books Table */}
                {!loading && !error && filteredBooks.length > 0 && (

                    <table>

                        <thead>
                            <tr>
                                <th>ISBN</th>
                                <th>Title</th>
                                <th>Author</th>
                                <th>Year</th>
                                <th>Status</th>
                                <th>Actions</th>
                            </tr>
                        </thead>

                        <tbody>
                            {filteredBooks.map((book) => (

                                <tr key={book.isbn}>
                                    <td>{book.isbn}</td>
                                    <td>{book.title}</td>
                                    <td>{book.author}</td>
                                    <td>{book.year}</td>
                                    <td>
                                        {book.available
                                            ? 'Available'
                                            : 'Borrowed'}
                                    </td>
                                     <td>
                                        <button
                                            onClick={() => handleDeleteBook(book.isbn)}
                                        >
                                            Delete
                                        </button>
                                    </td>
                                </tr>

                            ))}
                        </tbody>

                    </table>

                )}

            </section>

            {/* Members Section */}
            <section className="section">
                <h2>Library Members</h2>

                <button onClick={fetchMembers}>
                    Refresh Members
                </button>

                {members.length === 0 ? (
                    <p>No members registered yet.</p>
                ) : (
                    <table>
                        <thead>
                            <tr>
                                <th>Member ID</th>
                                <th>Name</th>
                                <th>Email</th>
                                <th>Actions</th>
                            </tr>
                        </thead>

                        <tbody>
                            {members.map((member) => (
                                <tr key={member.memberId}>
                                    <td>{member.memberId}</td>
                                    <td>{member.name}</td>
                                    <td>{member.email}</td>
                                    <td>
                                        <button
                                            onClick={() => handleDeleteMember(member.memberId)}
                                        >
                                            Delete
                                        </button>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                )}
            </section>

        </div>
    );
}

export default App;
