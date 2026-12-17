package com.hcl.day28.service;

import com.hcl.day28.dto.BookDtos.*;
import com.hcl.day28.model.Book;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class BookService {

    private final Map<Long, Book> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public BookService() {
        createBook(new CreateBookRequest("978-0134685991", "Effective Java", "Joshua Bloch", 2018, true));
        createBook(new CreateBookRequest("978-1617294945", "Spring in Action", "Craig Walls", 2022, true));
        createBook(new CreateBookRequest("978-0132350884", "Clean Code", "Robert Martin", 2008, false));
    }

    public List<BookResponse> findBooks(String author, String title, Boolean available) {
        return store.values().stream()
                .filter(b -> author == null || author.isBlank()
                        || b.getAuthor().toLowerCase().contains(author.strip().toLowerCase()))
                .filter(b -> title == null || title.isBlank()
                        || b.getTitle().toLowerCase().contains(title.strip().toLowerCase()))
                .filter(b -> available == null || b.isAvailable() == available)
                .sorted(Comparator.comparing(Book::getId))
                .map(this::toResponse)
                .toList();
    }

    public BookResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    public BookResponse createBook(CreateBookRequest request) {
        String isbn = request.isbn().strip();
        boolean duplicate = store.values().stream().anyMatch(b -> b.getIsbn().equalsIgnoreCase(isbn));
        if (duplicate) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "ISBN already exists: " + isbn);
        }
        long id = sequence.incrementAndGet();
        boolean available = request.available() == null || request.available();
        Book book = new Book(id, isbn, request.title().strip(), request.author().strip(),
                request.publicationYear(), available);
        store.put(id, book);
        return toResponse(book);
    }

    public BookResponse replaceBook(Long id, CreateBookRequest request) {
        Book book = findOrThrow(id);
        book.setIsbn(request.isbn().strip());
        book.setTitle(request.title().strip());
        book.setAuthor(request.author().strip());
        book.setPublicationYear(request.publicationYear());
        book.setAvailable(request.available() == null || request.available());
        return toResponse(book);
    }

    public BookResponse patchBook(Long id, PatchBookRequest request) {
        Book book = findOrThrow(id);
        if (request.title() != null && !request.title().isBlank()) {
            book.setTitle(request.title().strip());
        }
        if (request.author() != null && !request.author().isBlank()) {
            book.setAuthor(request.author().strip());
        }
        if (request.publicationYear() != null) {
            book.setPublicationYear(request.publicationYear());
        }
        if (request.available() != null) {
            book.setAvailable(request.available());
        }
        return toResponse(book);
    }

    public void deleteBook(Long id) {
        if (store.remove(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found: " + id);
        }
    }

    private Book findOrThrow(Long id) {
        Book book = store.get(id);
        if (book == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found: " + id);
        }
        return book;
    }

    private BookResponse toResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getIsbn(),
                book.getTitle(),
                book.getAuthor(),
                book.getPublicationYear(),
                book.isAvailable()
        );
    }
}
