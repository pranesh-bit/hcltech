package com.hcl.day30.service;

import com.hcl.day30.dto.BookDtos.BookResponse;
import com.hcl.day30.dto.BookDtos.CreateBookRequest;
import com.hcl.day30.exception.GlobalExceptionHandler.BookNotFoundException;
import com.hcl.day30.exception.GlobalExceptionHandler.DuplicateIsbnException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ValidatedBookService {

    private final Map<Long, BookResponse> store = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(0);

    public ValidatedBookService() {
        create(new CreateBookRequest(
                "978-0134685991", "Effective Java", "Joshua Bloch",
                "editorial@addison-wesley.com", new BigDecimal("54.99"), 2018));
    }

    public List<BookResponse> listAll() {
        return store.values().stream().sorted(Comparator.comparing(BookResponse::id)).toList();
    }

    public BookResponse getById(Long id) {
        BookResponse found = store.get(id);
        if (found == null) {
            throw new BookNotFoundException("Book not found with id: " + id);
        }
        return found;
    }

    public BookResponse create(CreateBookRequest request) {
        String isbn = request.isbn().strip();
        boolean exists = store.values().stream().anyMatch(b -> b.isbn().equalsIgnoreCase(isbn));
        if (exists) {
            throw new DuplicateIsbnException("ISBN already exists: " + isbn);
        }
        long id = seq.incrementAndGet();
        BookResponse response = new BookResponse(
                id, isbn, request.title().strip(), request.author().strip(),
                request.publisherEmail().strip(), request.price(), request.publicationYear());
        store.put(id, response);
        return response;
    }
}
