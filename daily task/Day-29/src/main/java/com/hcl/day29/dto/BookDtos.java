package com.hcl.day29.dto;

import java.util.List;

public final class BookDtos {

    private BookDtos() {
    }

    public record AuthorResponse(
            Long id,
            String name,
            String country
    ) {}

    public record CreateBookRequest(
            Long authorId,
            String isbn,
            String title,
            int publicationYear,
            Boolean available
    ) {}

    public record PatchBookRequest(
            String title,
            Integer publicationYear,
            Boolean available
    ) {}

    public record BookResponse(
            Long id,
            Long authorId,
            String isbn,
            String title,
            String authorName,
            int publicationYear,
            boolean available
    ) {}

    public record BookCollectionResponse(
            int count,
            List<BookResponse> books
    ) {}
}
