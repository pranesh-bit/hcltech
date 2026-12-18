package com.hcl.day29.controller;

import com.hcl.day29.dto.BookDtos.*;
import com.hcl.day29.service.BookCatalogService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class BookAndAuthorController {

    private final BookCatalogService catalogService;

    public BookAndAuthorController(BookCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping(
            value = "/books",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
    )
    public BookCollectionResponse listBooks(
            @RequestParam(required = false) String author,
            @RequestParam(required = false) Boolean available
    ) {
        return catalogService.listBooks(author, available);
    }

    @GetMapping(
            value = "/books/{id}",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
    )
    public BookResponse getBook(@PathVariable Long id) {
        return catalogService.getBook(id);
    }

    @PostMapping(
            value = "/books",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
    )
    public ResponseEntity<BookResponse> createBook(@RequestBody CreateBookRequest request) {
        BookResponse created = catalogService.createBook(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PatchMapping(
            value = "/books/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
    )
    public BookResponse patchBook(@PathVariable Long id, @RequestBody PatchBookRequest request) {
        return catalogService.patchBook(id, request);
    }

    @DeleteMapping("/books/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        catalogService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(
            value = "/authors",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
    )
    public List<AuthorResponse> listAuthors() {
        return catalogService.listAuthors();
    }

    @GetMapping(
            value = "/authors/{authorId}/books",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
    )
    public BookCollectionResponse listBooksByAuthor(@PathVariable Long authorId) {
        return catalogService.listBooksByAuthor(authorId);
    }
}
