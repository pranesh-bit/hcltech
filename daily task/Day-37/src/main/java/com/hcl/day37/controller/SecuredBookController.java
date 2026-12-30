package com.hcl.day37.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

@RestController
@RequestMapping("/api/v1")
public class SecuredBookController {

    public record BookItem(Long id, String title, String author) {}
    public record CreateBookRequest(@NotBlank String title, @NotBlank String author) {}

    private final List<BookItem> books = new CopyOnWriteArrayList<>(List.of(
            new BookItem(1L, "Clean Code", "Robert C. Martin"),
            new BookItem(2L, "Effective Java", "Joshua Bloch")
    ));

    @GetMapping("/public/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }

    @GetMapping("/books")
    public List<BookItem> listBooks() {
        return new ArrayList<>(books);
    }

    @PostMapping("/books")
    public ResponseEntity<BookItem> addBook(@Valid @RequestBody CreateBookRequest request) {
        BookItem created = new BookItem((long) (books.size() + 1), request.title(), request.author());
        books.add(created);
        return ResponseEntity.created(URI.create("/api/v1/books/" + created.id())).body(created);
    }

    @DeleteMapping("/books/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        books.removeIf(b -> b.id().equals(id));
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/audit")
    public Map<String, Object> adminAudit() {
        return Map.of("catalogCount", books.size(), "access", "ADMIN_ONLY");
    }
}
