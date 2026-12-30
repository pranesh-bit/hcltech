package com.hcl.day33.service;

import com.hcl.day33.entity.AuthorEntity;
import com.hcl.day33.entity.BookItemEntity;
import com.hcl.day33.entity.BorrowRecordEntity;
import com.hcl.day33.repository.AuthorRepository;
import com.hcl.day33.repository.BookItemRepository;
import com.hcl.day33.repository.BorrowRecordRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LibraryBorrowService {

    private final AuthorRepository authorRepository;
    private final BookItemRepository bookItemRepository;
    private final BorrowRecordRepository borrowRecordRepository;

    public LibraryBorrowService(
            AuthorRepository authorRepository,
            BookItemRepository bookItemRepository,
            BorrowRecordRepository borrowRecordRepository
    ) {
        this.authorRepository = authorRepository;
        this.bookItemRepository = bookItemRepository;
        this.borrowRecordRepository = borrowRecordRepository;
    }

    public record BookSummary(Long id, String title, String authorName, int stockCount, Long version) {}
    public record AuthorWithBooks(Long id, String name, List<String> bookTitles) {}
    public record BorrowReceipt(Long recordId, String bookTitle, String borrowerName, int remainingStock) {}

    @Transactional(readOnly = true)
    public Page<BookSummary> listBooks(Pageable pageable) {
        return bookItemRepository.findAllWithAuthor(pageable)
                .map(b -> new BookSummary(b.getId(), b.getTitle(), b.getAuthor().getName(),
                        b.getStockCount(), b.getVersion()));
    }

    @Transactional(readOnly = true)
    public List<AuthorWithBooks> listAuthorsWithoutNPlusOne() {
        return authorRepository.findAllWithBooksFetchJoin().stream()
                .map(a -> new AuthorWithBooks(
                        a.getId(),
                        a.getName(),
                        a.getBooks().stream().map(BookItemEntity::getTitle).toList()))
                .toList();
    }

    @Transactional(rollbackFor = IllegalStateException.class)
    public BorrowReceipt borrowBook(Long bookId, String borrowerName, boolean simulateFailure) {
        BookItemEntity book = bookItemRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + bookId));
        if (book.getStockCount() <= 0) {
            throw new IllegalStateException("Book out of stock: " + book.getTitle());
        }

        book.setStockCount(book.getStockCount() - 1);
        bookItemRepository.save(book);

        BorrowRecordEntity record = borrowRecordRepository.save(new BorrowRecordEntity(book, borrowerName));
        if (simulateFailure) {
            throw new IllegalStateException("Simulated downstream receipt error -> rolling back stock and borrow record");
        }
        return new BorrowReceipt(record.getId(), book.getTitle(), record.getBorrowerName(), book.getStockCount());
    }
}
