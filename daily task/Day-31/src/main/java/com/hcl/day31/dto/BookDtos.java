package com.hcl.day31.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public final class BookDtos {

    private BookDtos() {
    }

    @Schema(description = "Request payload to register a new book in the catalog")
    public record CreateBookRequest(
            @NotBlank(message = "ISBN is required")
            @Pattern(regexp = "^97[89]-\\d{10}$", message = "ISBN-13 must match 978-XXXXXXXXXX")
            @Schema(description = "Unique ISBN-13 identifier", example = "978-0134685991")
            String isbn,

            @NotBlank(message = "Title is required")
            @Size(min = 2, max = 150)
            @Schema(description = "Book title", example = "Effective Java (3rd Edition)")
            String title,

            @NotBlank(message = "Author is required")
            @Schema(description = "Primary author", example = "Joshua Bloch")
            String author,

            @NotNull
            @Positive
            @Schema(description = "Retail list price in USD", example = "54.99")
            BigDecimal price,

            @Min(1450) @Max(2100)
            @Schema(description = "Year published", example = "2018")
            int publicationYear
    ) {}

    @Schema(description = "Book representation returned by the API")
    public record BookResponse(
            @Schema(description = "Surrogate book ID", example = "1")
            Long id,
            @Schema(example = "978-0134685991")
            String isbn,
            @Schema(example = "Effective Java (3rd Edition)")
            String title,
            @Schema(example = "Joshua Bloch")
            String author,
            @Schema(example = "54.99")
            BigDecimal price,
            @Schema(example = "2018")
            int publicationYear
    ) {}
}
