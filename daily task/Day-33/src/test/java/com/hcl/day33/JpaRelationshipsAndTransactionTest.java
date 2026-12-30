package com.hcl.day33;

import com.hcl.day33.entity.AuthorEntity;
import com.hcl.day33.entity.BookItemEntity;
import com.hcl.day33.repository.AuthorRepository;
import com.hcl.day33.repository.BookItemRepository;
import com.hcl.day33.repository.BorrowRecordRepository;
import com.hcl.day33.service.LibraryBorrowService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class JpaRelationshipsAndTransactionTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private BookItemRepository bookItemRepository;

    @Autowired
    private BorrowRecordRepository borrowRecordRepository;

    @Autowired
    private LibraryBorrowService borrowService;

    private Long savedBookId;

    @BeforeEach
    void setUp() {
        borrowRecordRepository.deleteAll();
        bookItemRepository.deleteAll();
        authorRepository.deleteAll();

        AuthorEntity bloch = new AuthorEntity("Joshua Bloch");
        bloch.addBook(new BookItemEntity("Effective Java", 3));
        bloch.addBook(new BookItemEntity("Java Puzzlers", 2));
        authorRepository.save(bloch);

        AuthorEntity martin = new AuthorEntity("Robert C. Martin");
        martin.addBook(new BookItemEntity("Clean Code", 5));
        authorRepository.save(martin);

        savedBookId = bookItemRepository.findAll().get(0).getId();
    }

    @Test
    void paginationSortingAndFetchJoinAvoidNPlusOne() throws Exception {
        mockMvc.perform(get("/api/v1/books")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sort", "title,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.content[0].title").value("Clean Code"));

        mockMvc.perform(get("/api/v1/authors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].bookTitles.length()").value(2));
    }

    @Test
    void transactionalBorrowRollsBackStockAndRecordOnFailure() {
        int initialStock = bookItemRepository.findById(savedBookId).orElseThrow().getStockCount();

        assertThrows(IllegalStateException.class,
                () -> borrowService.borrowBook(savedBookId, "Pranesh", true));

        assertEquals(initialStock, bookItemRepository.findById(savedBookId).orElseThrow().getStockCount());
        assertEquals(0L, borrowRecordRepository.count());

        borrowService.borrowBook(savedBookId, "Pranesh", false);
        assertEquals(initialStock - 1, bookItemRepository.findById(savedBookId).orElseThrow().getStockCount());
        assertEquals(1L, borrowRecordRepository.count());
    }

    @Test
    void optimisticLockVersionPreventsLostUpdates() {
        BookItemEntity txOneCopy = bookItemRepository.findById(savedBookId).orElseThrow();
        BookItemEntity txTwoCopy = bookItemRepository.findById(savedBookId).orElseThrow();

        txOneCopy.setStockCount(10);
        bookItemRepository.saveAndFlush(txOneCopy);

        txTwoCopy.setStockCount(99);
        assertThrows(ObjectOptimisticLockingFailureException.class,
                () -> bookItemRepository.saveAndFlush(txTwoCopy));
    }
}
