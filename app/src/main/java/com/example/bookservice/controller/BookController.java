package com.example.bookservice.controller;

import com.example.bookservice.model.Book;
import com.example.bookservice.service.BookService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.Map;

// @RestController = @Controller + @ResponseBody
// All return values are automatically serialised to JSON.
@RestController
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;

    // Constructor injection — preferred over @Autowired field injection.
    // Makes dependencies explicit and easier to unit test.
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    // GET /books → list all books
    // Generates INFO log: "Fetching all books"
    @GetMapping
    public Collection<Book> listBooks() {
        return bookService.findAll();
    }

    // GET /books/{id} → single book or 404
    // GET /books/99  → BookNotFoundException → GlobalExceptionHandler → ERROR log
    @GetMapping("/{id}")
    public Book getBook(@PathVariable Long id) {
        return bookService.findById(id);
    }

    // POST /books  body: { "title": "...", "author": "..." }
    // Returns 201 Created on success
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book createBook(@RequestBody Map<String, String> body) {
        // Validation happens inside BookService — IllegalArgumentException
        // is caught by GlobalExceptionHandler and returns 400.
        return bookService.save(body.get("title"), body.get("author"));
    }

    // DELETE /books/{id} → 204 No Content or 404
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBook(@PathVariable Long id) {
        bookService.delete(id);
    }
}
