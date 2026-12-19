package com.hcl.day30.dto;

import com.hcl.day30.validation.ValidIsbn;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public final class BookDtos {

    private BookDtos() {
    }

    public record CreateBookRequest(
            @NotBlank(message = "ISBN is required")
            @ValidIsbn
            String isbn,

            @NotBlank(message = "Title is required")
            @Size(min = 2, max = 150, message = "Title must be 2-150 characters")
            String title,

            @NotBlank(message = "Author is required")
            @Size(max = 100, message = "Author must not exceed 100 characters")
            String author,

            @NotBlank(message = "Publisher contact email is required")
            @Email(message = "Publisher email must be valid")
            String publisherEmail,

            @NotNull(message = "Price is required")
            @Positive(message = "Price must be greater than zero")
            BigDecimal price,

            @Min(value = 1450, message = "Publication year must be >= 1450")
            @Max(value = 2100, message = "Publication year must be <= 2100")
            int publicationYear
    ) {}

    public record BookResponse(
            Long id,
            String isbn,
            String title,
            String author,
            String publisherEmail,
            BigDecimal price,
            int publicationYear
    ) {}
}
