package com.hcl.day30.controller;

import com.hcl.day30.dto.BookDtos.BookResponse;
import com.hcl.day30.dto.BookDtos.CreateBookRequest;
import com.hcl.day30.service.ValidatedBookService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/books")
public class ValidatedBookController {

    private final ValidatedBookService service;

    public ValidatedBookController(ValidatedBookService service) {
        this.service = service;
    }

    @GetMapping
    public List<BookResponse> listAll() {
        return service.listAll();
    }

    @GetMapping("/{id}")
    public BookResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    public ResponseEntity<BookResponse> create(@Valid @RequestBody CreateBookRequest request) {
        BookResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }
}
