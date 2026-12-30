package com.hcl.day33.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "borrow_records")
public class BorrowRecordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private BookItemEntity book;

    @Column(nullable = false, length = 100)
    private String borrowerName;

    @Column(nullable = false)
    private Instant borrowedAt = Instant.now();

    public BorrowRecordEntity() {
    }

    public BorrowRecordEntity(BookItemEntity book, String borrowerName) {
        this.book = book;
        this.borrowerName = borrowerName;
    }

    public Long getId() { return id; }
    public BookItemEntity getBook() { return book; }
    public String getBorrowerName() { return borrowerName; }
    public Instant getBorrowedAt() { return borrowedAt; }
}
