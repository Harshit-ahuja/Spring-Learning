package com.springlearning.harshit.module3HibernateAndSpringDataJPA.repositories;

import com.springlearning.harshit.module3HibernateAndSpringDataJPA.entities.ProductEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/*
 * JpaRepository<ProductEntity, Long>: ProductEntity = entity type, Long = type of its @Id field.
 *
 * JpaRepository extends all the interfaces below (directly or indirectly),
 * so extending it alone gives us everything:
 *
 *   Repository                        (empty marker interface, helps Spring detect repositories)
 *    ├── CrudRepository               save, saveAll, findById, findAll, findAllById,
 *    │    │                           existsById, count, deleteById, delete, deleteAll
 *    │    └── ListCrudRepository      same methods, but return List instead of Iterable
 *    └── PagingAndSortingRepository   findAll(Sort), findAll(Pageable) -> Page
 *         └── ListPagingAndSortingRepository   findAll(Sort) returns List instead of Iterable
 *   QueryByExampleExecutor            search using a partly filled entity:
 *                                     findAll(Example.of(entity)), findOne, count, exists
 *
 *   JpaRepository extends ListCrudRepository + ListPagingAndSortingRepository
 *   + QueryByExampleExecutor, and adds JPA-specific methods:
 *     flush, saveAndFlush, saveAllAndFlush, deleteAllInBatch, deleteAllByIdInBatch,
 *     getReferenceById
 *
 * Note: since Spring Data 3.0, PagingAndSortingRepository no longer extends CrudRepository.
 *
 * @Repository is optional here: Spring Data already detects interfaces that extend
 * JpaRepository. Keeping it just makes the intent explicit.
 */
@Repository
public interface ProductRepository extends JpaRepository<ProductEntity, Long> {

    List<ProductEntity> findByTitle(String title);

    /* Spring parses this method into: findBy + CreatedAt + After
       It converts 'CreatedAt' to camelCase ('createdAt') to match the Java Entity field via reflection,
       which Hibernate then maps to the SQL column (created_at)
     */
    List<ProductEntity> findByCreatedAtAfter(LocalDateTime after);

    List<ProductEntity> findByQuantityAndPrice(int quantity, BigDecimal price);

    List<ProductEntity> findByQuantityGreaterThanOrPriceLessThan(int quantity, BigDecimal price);

    List<ProductEntity> findByTitleLike(String title);

    List<ProductEntity> findByTitleContaining(String title);

    List<ProductEntity> findByTitleContainingIgnoreCase(String title);

    Optional<ProductEntity> findByTitleAndPrice(String title, BigDecimal price);


    /* This is JPQL. It lets us provide custom query that should run when the corresponding method is called.
       Notice that here too, we are just working with java entity name - 'ProductEntity'
       and java variable names 'title' & 'quantity'.
       We aren't working with DB table name and DB column names like 'product_table' & 'product_title'
       JPQL just works with java entity names and then later on during execution, hibernate converts this JPQL
       into native SQL that works with the DB names.
     */
    @Query("select e from ProductEntity e where e.title=?1 and e.quantity=?2") // Can write 'e.title=:title and e.quantity=:quantity' as well
    List<ProductEntity> findByTitleAndQuantity(String title, int quantity);


    // Sorting
    List<ProductEntity> findByOrderByPrice();

    List<ProductEntity> findByOrderByTitleDesc();

    List<ProductEntity> findByTitleContainingOrderByPrice(String title);

    List<ProductEntity> findBy(Sort sort);


    // Paging
    List<ProductEntity> findByTitleContainingIgnoreCase(String title, Pageable pageable);
}



/*
 * WHO PROVIDES THE IMPLEMENTATION OF THIS INTERFACE?
 *
 * We never write a class that implements ProductRepository. At startup, Spring creates
 * a PROXY object (a class generated in memory, no .java file) that implements this
 * interface, registers it as a bean and injects it wherever it's needed.
 *
 * Even if we only use ready-made methods (save, findById...), a proxy is ALWAYS injected,
 * never SimpleJpaRepository directly, because:
 *   1. SimpleJpaRepository does not implement ProductRepository, so the types won't match.
 *   2. The proxy adds extra layers before calling the real code:
 *        - Transaction: starts/commits a transaction (that's why save() works
 *          without @Transactional)
 *        - Exception translation: converts Hibernate/MySQL errors into Spring
 *          exceptions like DataIntegrityViolationException
 *        - Routing: sends each method call to the right place (see below)
 *
 * Where does a method call go inside the proxy?
 *   Ready-made (save, findById, findAll...) -> SimpleJpaRepository (Spring Data's built-in class)
 *   Derived (findByTitle, findByCreatedAtAfter...) -> query generated from the method name
 *                                                     at startup (typo = app won't start)
 *   @Query methods                          -> the JPQL we wrote
 *   All of them finally use Hibernate's EntityManager to run SQL on MySQL.
 *
 *   Flow: our code -> Proxy -> transaction start -> SimpleJpaRepository / generated query
 *         -> EntityManager (Hibernate) -> SQL -> MySQL -> transaction commit -> result
 *
 * WHO DOES WHAT?
 *   Spring Framework (core)
 *     - Dependency Injection: creates beans and injects them (IoC container)
 *     - Proxy-building machinery (ProxyFactory / AOP), transaction support (spring-tx)
 *   Spring Data JPA
 *     - Scans for interfaces extending JpaRepository
 *       (log: ".s.d.r.c.RepositoryConfigurationDelegate : Found 2 JPA repository interfaces")
 *     - JpaRepositoryFactory builds the proxy (using Spring Framework's ProxyFactory)
 *     - SimpleJpaRepository: code for save, findById etc.
 *     - Query derivation: turns findByTitle into JPQL
 *   Spring Boot
 *     - Auto-configuration: sees spring-boot-starter-data-jpa and turns on repository
 *       scanning automatically (without Boot we'd write @EnableJpaRepositories)
 *     - Reads application.properties and creates DataSource (Hikari pool),
 *       EntityManagerFactory and TransactionManager
 *   Hibernate
 *     - JPA implementation: EntityManager, maps entities to tables,
 *       converts JPQL to SQL and talks to MySQL
 *
 * HOW DOES THE PROXY GET INTO THE ApplicationContext IF WE DON'T USE BOOT ?
 *   Not via auto-configuration: @EnableJpaRepositories imports JpaRepositoriesRegistrar, a core
 *   Spring ImportBeanDefinitionRegistrar, which scans for repositories at startup and registers a
 *   JpaRepositoryFactoryBean for each one; its getObject() builds the proxy that becomes the bean.
 *
 *   Where to put @EnableJpaRepositories?
 *     - Plain Spring (no Boot): on a @Configuration class (along with DataSource,
 *       EntityManagerFactory and TransactionManager beans), e.g.
 *         @Configuration
 *         @EnableJpaRepositories(basePackages = "com.springlearning.harshit.module3HibernateAndSpringDataJPA.repositories")
 *         public class JpaConfig { ... }
 *
 *
 * IN CASE OF SPRING BOOT :
 *   Spring Boot: not needed, Boot adds it automatically and scans the main class's package
 *   and sub-packages. Add it yourself (on the main class or a @Configuration class) only if
 *   repositories live OUTSIDE the main class's package.
 *
 * Tip: the package in a log line tells who is talking:
 *   o.s.d = Spring Data, o.s.b = Spring Boot, o.h = Hibernate, com.zaxxer.hikari = connection pool
 *
 * To see the proxy yourself: System.out.println(productRepository.getClass());
 *   -> prints something like jdk.proxy2.$Proxy123
 */
