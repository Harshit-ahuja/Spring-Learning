package com.springlearning.harshit.module3HibernateAndSpringDataJPA.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
/*
 * CONSTRAINTS vs INDEXES
 *
 * Why the DB shows 3 constraints but 4 indexes?
 *   MySQL automatically creates an index for every PRIMARY KEY and UNIQUE constraint,
 *   because to check "does this value already exist?" on every insert, it needs a fast
 *   lookup (without an index it would scan the whole table).
 *     @Id                          -> PRIMARY constraint + PRIMARY index (auto)
 *     sku_unique                   -> constraint + index (auto)
 *     title_price_unique           -> constraint + index (auto)
 *     @Index sku_index             -> index only (created by us)
 *   Note: sku_index is REDUNDANT. sku_unique already indexes "sku", so a second index on
 *   the same column only slows down insert/update/delete and uses extra disk space.
 *   Rule: don't add @Index on a column that already has a unique constraint.
 *   Use @Index for columns you search/filter on often that are NOT unique.
 *
 * How are indexes used in queries?
 *   You never mention an index in the query. MySQL's query optimizer looks at the
 *   WHERE / ORDER BY / JOIN columns and picks a matching index automatically.
 *   e.g. productRepository.findBySku("ABC") -> WHERE sku = 'ABC' -> uses sku_unique.
 *   An auto index (from a unique constraint) and an @Index index are the same thing
 *   to the optimizer (both are B-tree indexes); both speed up queries equally.
 *
 * How to verify an index is used?
 *   Run: EXPLAIN SELECT * FROM product_table WHERE sku = 'ABC';
 *     key  -> which index was used (NULL = no index used)
 *     type -> const/ref = good, ALL = full table scan (slow)
 *     rows -> how many rows MySQL had to check (lower is better)
 *
 * Composite index (product_title, price) works LEFT to RIGHT (like a phone book
 * sorted by surname, then first name):
 *     WHERE product_title = ? AND price = ?   -> uses index
 *     WHERE product_title = ?                 -> uses index (first column)
 *     WHERE price = ?                         -> does NOT use index (first column skipped)
 *
 * When an index is NOT used even though it exists:
 *   - function on the column:   WHERE UPPER(sku) = 'ABC'
 *   - LIKE starting with %:     LIKE '%abc'  (but LIKE 'abc%' does use the index)
 *   - type mismatch:            WHERE sku = 123  (sku is a string)
 *   - small table, or most rows match: a full scan is cheaper, so MySQL skips the index
 *
 * Forcing an index (rarely needed, only if the optimizer picks a wrong one):
 *   SELECT * FROM product_table FORCE INDEX (sku_index) WHERE sku = 'ABC';
 */
@Table(
        name = "product_table",
//        catalog = "product_catalog", // Used to group multiple tables in a catalog
//        schema = "productSchema", // Useful when you want to define multiple schemas

        uniqueConstraints = {
                @UniqueConstraint(name = "sku_unique", columnNames = {"sku"}),
                @UniqueConstraint(name = "title_price_unique", columnNames = {"product_title", "price"}) // These are instruction for DB so we are using DB column name 'product_title'
        },
        indexes = {
                @Index(name = "sku_index", columnList = "sku")
        }
)
public class ProductEntity {

    /*
     * GenerationType = who creates the ID, and when.
     *
     * IDENTITY
     *   How: the id column is AUTO_INCREMENT. Hibernate sends INSERT without an id,
     *        the DB assigns the next number (1, 2, 3...) and returns it.
     *   Note: the id is only known AFTER the insert, so Hibernate fires the INSERT
     *         immediately on save() and cannot batch multiple inserts together.
     *   Use: MySQL/MariaDB, simple apps. (This is what we use here.)
     *   Why preferred despite no batching? Most apps insert only 1-2 rows per request,
     *        so batching gives no benefit anyway. And MySQL has no sequences, so the
     *        other options (TABLE, UUID) are slower; IDENTITY is the simplest and fastest.
     *        For real bulk inserts, skip JPA and use JdbcTemplate.batchUpdate().
     *
     * SEQUENCE
     *   How: the DB has a separate counter object (a "sequence"). Before inserting,
     *        Hibernate asks "SELECT nextval('product_seq')", gets the id, sets it on
     *        the entity, and only then does the INSERT.
     *        With allocationSize = 50 it reserves 50 ids in one call (1-50) and hands
     *        them out from memory, so fewer DB calls.
     *   Note: the id is known BEFORE the insert, so batch inserts work. You may see
     *         gaps in ids (e.g. after restart, the unused reserved ids are skipped).
     *   Use: PostgreSQL/Oracle, or when you insert lots of rows.
     *
     * TABLE
     *   How: a normal table (e.g. product_seq with one row "next_val") stores the counter.
     *        Hibernate locks that row, reads the value, increments it, then inserts.
     *   Note: locking makes it slow under load.
     *   Use: almost never; only when the DB supports neither identity nor sequences.
     *
     * AUTO (default if no strategy is given)
     *   How: Hibernate picks one based on the DB dialect:
     *        Postgres/Oracle/H2 -> SEQUENCE, MySQL -> TABLE (not IDENTITY!).
     *        Why TABLE on MySQL? MySQL has no sequences, and Hibernate prefers
     *        pre-fetching ids, so it falls back to TABLE instead of IDENTITY.
     *   Note: this is exactly why AUTO is a bad choice on MySQL: you silently get
     *         the slow TABLE strategy. On MySQL, always write IDENTITY explicitly.
     *   Use: quick demos; in real code specify the strategy explicitly.
     *
     * UUID (field type must be java.util.UUID)
     *   How: Java generates a random 128-bit id like "3f2a9c1e-..." in memory.
     *        No DB call at all, and it's unique across all servers and databases.
     *   Note: bigger (16 bytes vs 8), and random values make indexes slower.
     *   Use: microservices/distributed systems, or ids exposed in URLs (not guessable).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String sku;

    @Column(name = "product_title")
    private String title;

    private BigDecimal price;

    private Integer quantity;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
