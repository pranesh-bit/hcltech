# Day 33 — Spring Data JPA (Part 2): Relationships, Pagination, Fetch Join, @Transactional & @Version

## Topics Implemented
- `@OneToMany` / `@ManyToOne` bidirectional relationship between `AuthorEntity` and `BookItemEntity` (`FetchType.LAZY`).
- Pagination & sorting (`Pageable` + `Page<BookSummary>` + `countQuery`) via `BookItemRepository.findAllWithAuthor`.
- N+1 prevention via `@Query("SELECT DISTINCT a FROM AuthorEntity a LEFT JOIN FETCH a.books")` in `AuthorRepository`.
- `@Transactional(rollbackFor = IllegalStateException.class)` in `LibraryBorrowService.borrowBook` proving both `stockCount` decrement and `BorrowRecordEntity` insert roll back atomically on failure.
- `@Version` optimistic locking on `BookItemEntity` preventing lost updates (`ObjectOptimisticLockingFailureException`).

## Insurance Project Mapping (`project/`)
- JPA entity relationships: `CustomerEntity` 1:N `QuoteEntity`, `QuoteEntity` 1:0..1 `PolicyEntity`, `PolicyEntity` 1:N `ClaimEntity`, `ClaimEntity` 1:0..1 `SettlementEntity`.
- Pagination & sorting: `CustomerController`, `ProductController`, `QuoteAndPolicyController`, `ClaimController` (`@PageableDefault`).
- `@Transactional` rollback & fetch joins: `ClaimWorkflowJpaService.approveClaim` / `settleClaim` and `PolicyLifecycleJpaService.issuePolicyByQuoteIdOrCode` (paired with `@Version` / unique FK constraints).

## Run
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
mvn clean test
```
