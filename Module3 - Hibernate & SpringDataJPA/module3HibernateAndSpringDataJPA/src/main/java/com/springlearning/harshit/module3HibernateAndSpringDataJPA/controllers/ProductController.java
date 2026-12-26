package com.springlearning.harshit.module3HibernateAndSpringDataJPA.controllers;

import com.springlearning.harshit.module3HibernateAndSpringDataJPA.entities.ProductEntity;
import com.springlearning.harshit.module3HibernateAndSpringDataJPA.repositories.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(path = "/products")
public class ProductController {

    private final Integer PAGE_SIZE = 5;

    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }


    @GetMapping("/findByTitleContainingOrderByPrice")
    public List<ProductEntity> getAllProductsByTitleContaing_OrderedByPrice(@RequestParam(defaultValue = "pepsi") String title) {
        return productRepository.findByTitleContainingOrderByPrice(title);
    }

    @GetMapping("/orderByPrice")
    public List<ProductEntity> getAllProducts_OrderedByPrice() {
        return productRepository.findByOrderByPrice();
    }

    @GetMapping("/orderByTitleDesc")
    public List<ProductEntity> getAllProducts_OrderedByTitleDesc() {
        return productRepository.findByOrderByTitleDesc();
    }

    /* While OrderBy is enough to achieve sorting, OrderBy in the method name
       fixes the sort at compile time, so every new sort field or direction needs
       a new repository method and endpoint (tight coupling).

       In production, pass a Sort (or Pageable) parameter instead,
       so one endpoint handles any sort.

       OrderBy in the name is fine only when the sort never changes
       (e.g. latest orders first).
    */

    @GetMapping
    public List<ProductEntity> getAllProducts(@RequestParam(defaultValue = "id") String sortBy) {

        /* Sort class
           Where it comes from: org.springframework.data.domain.Sort (Spring Data Commons, which comes
           with spring-boot-starter-data-jpa). It describes "ORDER BY ..." without writing SQL.

           How to create it: there is no public constructor (new Sort() won't work).
           Use static factory methods, and the result is immutable (methods return a new Sort):
             Sort.by("price")                               -> ORDER BY price ASC (default direction is ASC)
             Sort.by("price", "title")                      -> ORDER BY price ASC, title ASC
             Sort.by(Sort.Direction.DESC, "price")          -> ORDER BY price DESC
             Sort.by(Sort.Direction.DESC, "title", "price") -> ORDER BY product_title DESC, price DESC.
             Sort.by("price").descending()                  -> ORDER BY price DESC
             Sort.by("price").and(Sort.by("title"))         -> ORDER BY price ASC, title ASC
             Sort.by(Sort.Order.desc("price"), Sort.Order.asc("id"))
                                                            -> ORDER BY price DESC, id ASC (different direction per field)
             Sort.unsorted()                                -> no sorting

           Parameters:
             property names  -> Java ENTITY FIELD names (like JPQL), e.g. "title", not "product_title"
             Sort.Direction  -> ASC or DESC (Sort.Direction.fromString("desc") converts a request param)
             Sort.Order      -> one field + its direction; extras: .ignoreCase(), .nullsFirst(), .nullsLast()

           How it's used: add a Sort parameter to a repository method (findBy(Sort sort)),
           and Spring Data adds the ORDER BY clause to the generated query.
           An unknown property name (e.g. sortBy=xyz) throws PropertyReferenceException.

           Below: sort by the requested field DESC, then by id ASC as a tie-breaker
           (first rows are sort in descending order as per sortBy.
           If 2 rows have same value in sortBy, they'll be sorted in ascending order by id as a tie breaker)
        */
        return productRepository.findBy(Sort.by(Sort.Order.desc(sortBy), Sort.Order.asc("id")));
    }


    // *** Pagination Implementation ***

    /* PAGINATION: instead of returning all rows at once, return them in small chunks (pages).
       e.g. 100 products with page size 5 -> 20 pages; page 0 = rows 1-5, page 1 = rows 6-10 ...
       Why: fetching thousands of rows at once is slow, uses a lot of memory and a big response.

       Where they come from: org.springframework.data.domain (Spring Data Commons, same as Sort).

       Pageable (interface)
         Describes WHICH page we want: page number (starts from 0), page size and an optional Sort.
         Add it as a parameter to a repository method and Spring Data adds LIMIT/OFFSET to the query:
           PageRequest.of(2, 5) -> SELECT ... LIMIT 5 OFFSET 10   (offset = pageNumber * pageSize)

       PageRequest (class that implements Pageable)
         No public constructor; create it with static factory methods (just like Sort):
           PageRequest.of(0, 5)                                   -> page 0, 5 rows, no sorting
           PageRequest.of(0, 5, Sort.by("price"))                 -> page 0, 5 rows, ORDER BY price ASC
           PageRequest.of(0, 5, Sort.Direction.DESC, "price")     -> page 0, 5 rows, ORDER BY price DESC
           PageRequest.ofSize(5)                                  -> page 0, 5 rows
         Pageable.unpaged()                                       -> no paging, return all rows
         Sort is applied BEFORE paging, so page 0 = first 5 rows of the sorted result.

       Page<T> (return type)
         The result: the rows of this page + info about all pages:
           getContent()       -> List<T> of rows in this page
           getTotalElements() -> total rows in the table (matching the query)
           getTotalPages()    -> total number of pages
           getNumber()        -> current page number
           hasNext(), isFirst(), isLast()
         Note: to know the totals, Spring runs an extra COUNT(*) query.

       Return type options in repository methods that take a Pageable:
         Page<T>  -> rows + totals (2 queries: data + count). Good for "Page 3 of 20" in UIs.
         Slice<T> -> rows + hasNext() only (no count query). Good for infinite scroll / "Load more".
         List<T>  -> only rows (no count query), e.g. findByTitleContainingIgnoreCase(title, pageable).

       How to use:
         Repository: Page<ProductEntity> findAll(Pageable pageable);   (already provided by
                     PagingAndSortingRepository) or add Pageable to a custom method:
                     List<ProductEntity> findByTitleContainingIgnoreCase(String title, Pageable pageable);
         Controller: Pageable pageable = PageRequest.of(pageNumber, PAGE_SIZE, sort);
                     productRepository.findAll(pageable).getContent();   // Page -> List

       Shortcut: Spring can build the Pageable from request params directly if the controller
       method has a Pageable parameter:  GET /products?page=0&size=5&sort=price,desc
    */
    @GetMapping("/page")
    public List<ProductEntity> getAllProductsInPage(
            @RequestParam(defaultValue = "0") Integer pageNumber,    // Page number starts from 0
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") String direction) {

         Pageable pageable = direction.contentEquals("DESC") ?
         PageRequest.of(pageNumber, PAGE_SIZE, Sort.Direction.DESC, sortBy)
         : PageRequest.of(pageNumber, PAGE_SIZE, Sort.Direction.ASC, sortBy);

        return productRepository.findAll(pageable).getContent();
    }


    // Filtering, Sorting and Pagination Combined
    @GetMapping("/page/filteredByTitle")
    public List<ProductEntity> getAllProductsInPageFilteredByTitle(
            @RequestParam(defaultValue = "") String title,
            @RequestParam(defaultValue = "0") Integer pageNumber,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") String direction) {

        Sort sort = direction.contentEquals("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNumber, PAGE_SIZE, sort);

        return productRepository.findByTitleContainingIgnoreCase(title, pageable);
    }

}
