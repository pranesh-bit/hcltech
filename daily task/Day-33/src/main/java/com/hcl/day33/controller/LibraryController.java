package com.hcl.day33.controller;

import com.hcl.day33.service.LibraryBorrowService;
import com.hcl.day33.service.LibraryBorrowService.AuthorWithBooks;
import com.hcl.day33.service.LibraryBorrowService.BookSummary;
import com.hcl.day33.service.LibraryBorrowService.BorrowReceipt;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class LibraryController {

    private final LibraryBorrowService service;

    public LibraryController(LibraryBorrowService service) {
        this.service = service;
    }

    @GetMapping("/books")
    public Page<BookSummary> listBooks(@PageableDefault(size = 5, sort = "title") Pageable pageable) {
        return service.listBooks(pageable);
    }

    @GetMapping("/authors")
    public List<AuthorWithBooks> listAuthors() {
        return service.listAuthorsWithoutNPlusOne();
    }

    @PostMapping("/books/{bookId}/borrow")
    public BorrowReceipt borrowBook(
            @PathVariable Long bookId,
            @RequestParam String borrowerName,
            @RequestParam(defaultValue = "false") boolean simulateFailure
    ) {
        return service.borrowBook(bookId, borrowerName, simulateFailure);
    }
}
