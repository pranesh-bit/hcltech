package com.hcl.day29.service;

import com.hcl.day29.dto.BookDtos.*;
import com.hcl.day29.model.Book;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class BookCatalogService {

    private final Map<Long, AuthorResponse> authors = new ConcurrentHashMap<>();
    private final Map<Long, Book> books = new ConcurrentHashMap<>();
    private final AtomicLong bookSeq = new AtomicLong(0);

    public BookCatalogService() {
        authors.put(1L, new AuthorResponse(1L, "Joshua Bloch", "USA"));
        authors.put(2L, new AuthorResponse(2L, "Craig Walls", "USA"));
        authors.put(3L, new AuthorResponse(3L, "Robert Martin", "USA"));

        createBook(new CreateBookRequest(1L, "978-0134685991", "Effective Java", 2018, true));
        createBook(new CreateBookRequest(1L, "978-0321336781", "Java Puzzlers", 2005, true));
        createBook(new CreateBookRequest(2L, "978-1617294945", "Spring in Action", 2022, true));
        createBook(new CreateBookRequest(3L, "978-0132350884", "Clean Code", 2008, false));
    }

    public List<AuthorResponse> listAuthors() {
        return authors.values().stream()
                .sorted(Comparator.comparing(AuthorResponse::id))
                .toList();
    }

    public BookCollectionResponse listBooks(String author, Boolean available) {
        List<BookResponse> items = books.values().stream()
                .filter(b -> author == null || author.isBlank()
                        || b.getAuthorName().toLowerCase().contains(author.strip().toLowerCase()))
                .filter(b -> available == null || b.isAvailable() == available)
                .sorted(Comparator.comparing(Book::getId))
                .map(this::toResponse)
                .toList();
        return new BookCollectionResponse(items.size(), items);
    }

    public BookCollectionResponse listBooksByAuthor(Long authorId) {
        if (!authors.containsKey(authorId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Author not found: " + authorId);
        }
        List<BookResponse> items = books.values().stream()
                .filter(b -> b.getAuthorId().equals(authorId))
                .sorted(Comparator.comparing(Book::getId))
                .map(this::toResponse)
                .toList();
        return new BookCollectionResponse(items.size(), items);
    }

    public BookResponse getBook(Long id) {
        return toResponse(findBookOrThrow(id));
    }

    public BookResponse createBook(CreateBookRequest request) {
        AuthorResponse author = authors.get(request.authorId());
        if (author == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Author not found: " + request.authorId());
        }
        long id = bookSeq.incrementAndGet();
        boolean available = request.available() == null || request.available();
        Book book = new Book(id, author.id(), request.isbn().strip(),
                request.title().strip(), author.name(), request.publicationYear(), available);
        books.put(id, book);
        return toResponse(book);
    }

    public BookResponse patchBook(Long id, PatchBookRequest request) {
        Book book = findBookOrThrow(id);
        if (request.title() != null && !request.title().isBlank()) {
            book.setTitle(request.title().strip());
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
        if (books.remove(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found: " + id);
        }
    }

    private Book findBookOrThrow(Long id) {
        Book book = books.get(id);
        if (book == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found: " + id);
        }
        return book;
    }

    private BookResponse toResponse(Book b) {
        return new BookResponse(
                b.getId(),
                b.getAuthorId(),
                b.getIsbn(),
                b.getTitle(),
                b.getAuthorName(),
                b.getPublicationYear(),
                b.isAvailable()
        );
    }
}
