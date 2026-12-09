-- Mini Library Console Project
-- PostgreSQL database schema for library_db
-- Run this script after creating and connecting to library_db.

BEGIN;

-- Stores the books managed by the library.
CREATE TABLE IF NOT EXISTS books (
    isbn VARCHAR(20) PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    year INTEGER NOT NULL CHECK (year > 0),
    available BOOLEAN NOT NULL DEFAULT TRUE
);

-- Stores registered library members.
CREATE TABLE IF NOT EXISTS members (
    member_id VARCHAR(20) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL
);

-- Stores currently active book loans.
-- A member can borrow multiple books, but each ISBN can appear only once,
-- so a book can be borrowed by only one member at a time.
CREATE TABLE IF NOT EXISTS borrowed_books (
    member_id VARCHAR(20) NOT NULL,
    isbn VARCHAR(20) NOT NULL,
    borrowed_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (member_id, isbn),
    UNIQUE (isbn),
    FOREIGN KEY (member_id) REFERENCES members(member_id),
    FOREIGN KEY (isbn) REFERENCES books(isbn)
);

COMMIT;