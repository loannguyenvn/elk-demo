package com.example.bookservice.exception;

// Custom exception thrown when a book ID is not found.
// The GlobalExceptionHandler catches this and logs it as ERROR,
// giving us testable error log entries in Kibana.
public class BookNotFoundException extends RuntimeException {

    private final Long bookId;

    public BookNotFoundException(Long bookId) {
        super("Book not found with id: " + bookId);
        this.bookId = bookId;
    }

    public Long getBookId() { return bookId; }
}
