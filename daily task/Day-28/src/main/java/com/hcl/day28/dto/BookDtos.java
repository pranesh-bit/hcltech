package com.hcl.day28.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class BookDtos {

    private BookDtos() {
    }

    public record CreateBookRequest(
            @NotBlank(message = "ISBN is required")
            @Size(min = 5, max = 20, message = "ISBN must be 5-20 characters")
            String isbn,

            @NotBlank(message = "Title is required")
            @Size(max = 150, message = "Title must not exceed 150 characters")
            String title,

            @NotBlank(message = "Author is required")
            @Size(max = 100, message = "Author must not exceed 100 characters")
            String author,

            @Min(value = 1450, message = "Publication year must be >= 1450")
            @Max(value = 2100, message = "Publication year must be <= 2100")
            int publicationYear,

            Boolean available
    ) {}

    public record PatchBookRequest(
            String title,
            String author,
            @Min(value = 1450, message = "Publication year must be >= 1450")
            @Max(value = 2100, message = "Publication year must be <= 2100")
            Integer publicationYear,
            Boolean available
    ) {}

    public record BookResponse(
            Long id,
            String isbn,
            String title,
            String author,
            int publicationYear,
            boolean available
    ) {}
}
