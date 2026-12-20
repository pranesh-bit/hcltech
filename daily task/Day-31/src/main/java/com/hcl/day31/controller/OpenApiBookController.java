package com.hcl.day31.controller;

import com.hcl.day31.dto.BookDtos.BookResponse;
import com.hcl.day31.dto.BookDtos.CreateBookRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/v1/books")
@Tag(name = "Books Catalog", description = "OpenAPI-documented Books CRUD endpoints with examples & ProblemDetail errors")
public class OpenApiBookController {

    private final Map<Long, BookResponse> store = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(0);

    public OpenApiBookController() {
        long id = seq.incrementAndGet();
        store.put(id, new BookResponse(id, "978-0134685991", "Effective Java",
                "Joshua Bloch", new BigDecimal("54.99"), 2018));
    }

    @GetMapping
    @Operation(summary = "List all books", description = "Returns all catalog books sorted by ID.")
    @ApiResponse(responseCode = "200", description = "Books retrieved successfully")
    public List<BookResponse> listBooks() {
        return store.values().stream().sorted(Comparator.comparing(BookResponse::id)).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a book by ID")
    @ApiResponse(responseCode = "200", description = "Book found")
    @ApiResponse(responseCode = "404", description = "Book not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Object> getBook(
            @Parameter(description = "Numeric book ID", example = "1") @PathVariable Long id,
            HttpServletRequest request
    ) {
        BookResponse book = store.get(id);
        if (book == null) {
            ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Book not found: " + id);
            pd.setTitle("Book Not Found");
            pd.setInstance(URI.create(request.getRequestURI()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(pd);
        }
        return ResponseEntity.ok(book);
    }

    @PostMapping
    @Operation(summary = "Create a new book", description = "Validates request payload and rejects duplicate ISBNs.")
    @ApiResponse(responseCode = "201", description = "Book created with Location header")
    @ApiResponse(responseCode = "400", description = "Bean validation failure",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Duplicate ISBN conflict",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Object> createBook(@Valid @RequestBody CreateBookRequest request, HttpServletRequest httpReq) {
        boolean dup = store.values().stream().anyMatch(b -> b.isbn().equalsIgnoreCase(request.isbn().strip()));
        if (dup) {
            ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                    HttpStatus.CONFLICT, "ISBN already exists: " + request.isbn());
            pd.setTitle("Duplicate ISBN");
            pd.setInstance(URI.create(httpReq.getRequestURI()));
            return ResponseEntity.status(HttpStatus.CONFLICT).body(pd);
        }
        long id = seq.incrementAndGet();
        BookResponse created = new BookResponse(id, request.isbn().strip(), request.title().strip(),
                request.author().strip(), request.price(), request.publicationYear());
        store.put(id, created);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a book by ID")
    @ApiResponse(responseCode = "204", description = "Book deleted")
    @ApiResponse(responseCode = "404", description = "Book not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        if (store.remove(id) == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    @RestControllerAdvice
    public static class ValidationAdvice {
        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ProblemDetail handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
            ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Validation failed");
            pd.setTitle("Validation Error");
            pd.setInstance(URI.create(request.getRequestURI()));
            pd.setProperty("errors", ex.getBindingResult().getFieldErrors().stream()
                    .map(e -> e.getField() + ": " + e.getDefaultMessage()).toList());
            return pd;
        }
    }
}
