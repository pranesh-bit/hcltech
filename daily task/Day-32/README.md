# Day 32 — Spring Data JPA (Part 1): Books API + Flyway Migrations

## Topics Implemented
- JPA entity mapping (`@Entity`, `@Table`, `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`, `@Column`) in `BookEntity`.
- `JpaRepository` derived query method (`findByAuthorContainingIgnoreCase`), uniqueness check (`existsByIsbn`), and JPQL `@Query` (`findAffordableAvailableBooks`).
- Versioned Flyway SQL migrations (`V1__create_books_table.sql`, `V2__seed_initial_books.sql`) paired with `spring.jpa.hibernate.ddl-auto: validate` (MySQL-compatible SQL dialect).
- `BookJpaFlywayIntegrationTest` proving schema creation, seed rows, derived search, `@Query`, and persistence.

## Insurance Project Mapping (`project/`)
- Replaced in-memory maps with MySQL-backed JPA entities (`CustomerEntity`, `ProductEntity`, `QuoteEntity`, `PolicyEntity`, `ClaimEntity`, `SettlementEntity`) matching `project/sql/schema.sql`.
- Repository query methods implemented in `CustomerJpaRepository`, `ProductJpaRepository`, `QuoteJpaRepository`, `PolicyJpaRepository`, `ClaimJpaRepository`, and `SettlementJpaRepository`.

## Run
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
mvn clean test
# Run against local MySQL:
# $env:DB_URL="jdbc:mysql://localhost:3306/books_db?createDatabaseIfNotExist=true"; $env:DB_DRIVER="com.mysql.cj.jdbc.Driver"; $env:DB_USER="root"; $env:DB_PASS="..."; mvn spring-boot:run
```
