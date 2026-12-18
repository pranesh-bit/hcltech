package com.hcl.day29.model;

public class Book {

    private final Long id;
    private Long authorId;
    private String isbn;
    private String title;
    private String authorName;
    private int publicationYear;
    private boolean available;

    public Book(Long id, Long authorId, String isbn, String title, String authorName,
                int publicationYear, boolean available) {
        this.id = id;
        this.authorId = authorId;
        this.isbn = isbn;
        this.title = title;
        this.authorName = authorName;
        this.publicationYear = publicationYear;
        this.available = available;
    }

    public Long getId() { return id; }
    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }
    public int getPublicationYear() { return publicationYear; }
    public void setPublicationYear(int publicationYear) { this.publicationYear = publicationYear; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
}
