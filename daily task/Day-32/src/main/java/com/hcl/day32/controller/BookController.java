package com.hcl.day32.controller;

import com.hcl.day32.entity.BookEntity;
import com.hcl.day32.repository.BookRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    private final BookRepository bookRepository;

    public BookController(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public record CreateBookRequest(
            @NotBlank String isbn,
            @NotBlank String title,
            @NotBlank String author,
            @NotNull @DecimalMin("0.01") BigDecimal price,
            boolean available
    ) {}

    public record BookResponse(Long id, String isbn, String title, String author, BigDecimal price, boolean available) {}

    @PostMapping
    public ResponseEntity<BookResponse> createBook(@Valid @RequestBody CreateBookRequest request) {
        if (bookRepository.existsByIsbn(request.isbn().strip())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Duplicate ISBN: " + request.isbn());
        }
        BookEntity saved = bookRepository.save(new BookEntity(
                request.isbn().strip(),
                request.title().strip(),
                request.author().strip(),
                request.price(),
                request.available()
        ));
        return ResponseEntity.created(URI.create("/api/v1/books/" + saved.getId())).body(toResponse(saved));
    }

    @GetMapping
    public List<BookResponse> listBooks() {
        return bookRepository.findAll().stream().map(this::toResponse).toList();
    }

    @GetMapping("/search")
    public List<BookResponse> searchByAuthor(@RequestParam String author) {
        return bookRepository.findByAuthorContainingIgnoreCase(author).stream().map(this::toResponse).toList();
    }

    @GetMapping("/affordable")
    public List<BookResponse> findAffordable(@RequestParam BigDecimal maxPrice) {
        return bookRepository.findAffordableAvailableBooks(maxPrice).stream().map(this::toResponse).toList();
    }

    private BookResponse toResponse(BookEntity b) {
        return new BookResponse(b.getId(), b.getIsbn(), b.getTitle(), b.getAuthor(), b.getPrice(), b.isAvailable());
    }
}
