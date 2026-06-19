package com.example.bookservice.service;

import com.example.bookservice.exception.BookNotFoundException;
import com.example.bookservice.model.Book;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

// @Service marks this as a Spring-managed bean.
// ConcurrentHashMap + AtomicLong give us thread-safe in-memory storage
// without needing a database — perfect for an ELK demo.
@Service
public class BookService {

    private static final Logger log = LoggerFactory.getLogger(BookService.class);

    // Thread-safe map: bookId → Book
    private final Map<Long, Book> store = new ConcurrentHashMap<>();

    // AtomicLong for auto-incrementing IDs without synchronisation overhead
    private final AtomicLong idSequence = new AtomicLong(1);

    public BookService() {
        // Seed with sample data so GET /books isn't empty on first run.
        // These also let you verify INFO logs appear in Kibana at startup.
        save("Clean Code", "Robert C. Martin");
        save("The Pragmatic Programmer", "David Thomas");
    }

    public Collection<Book> findAll() {
        log.info("Fetching all books: count={}", store.size());
        return store.values();
    }

    public Book findById(Long id) {
        Book book = store.get(id);
        if (book == null) {
            // Throwing here propagates to GlobalExceptionHandler,
            // which logs the ERROR and returns 404.
            throw new BookNotFoundException(id);
        }
        log.info("Fetched book: id={} title={}", book.getId(), book.getTitle());
        return book;
    }

    public Book save(String title, String author) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title must not be blank");
        }
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Author must not be blank");
        }

        Long id = idSequence.getAndIncrement();
        Book book = new Book(id, title, author);
        store.put(id, book);

        log.info("Created book: id={} title={}", id, title);
        return book;
    }

    public void delete(Long id) {
        if (store.remove(id) == null) {
            throw new BookNotFoundException(id);
        }
        log.info("Deleted book: id={}", id);
    }
}
