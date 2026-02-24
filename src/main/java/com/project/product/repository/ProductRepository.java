package com.project.product.repository;

import com.project.product.dto.CategoryProductCount;
import com.project.product.entity.Category;
import com.project.product.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

//    @Query(value = "SELECT p.* FROM product p JOIN category c ON p.category_id = c.id", nativeQuery = true)
    @Query("SELECT p FROM Product p JOIN FETCH p.category")
    List<Product> findProducts();

    List<Product> findByCategory(Category category);
    boolean existsByNameIgnoreCase(String name);

//    @Query(value = "SELECT p.* FROM product p JOIN category c ON p.category_id = c.id WHERE p.stock > 0", nativeQuery = true)
    @Query("SELECT p FROM Product p JOIN FETCH p.category WHERE p.stock > 0")
    List<Product> findAvailableProducts();

    @Query("SELECT p FROM Product p JOIN FETCH p.category WHERE p.category.id = :categoryId")
    List<Product> findByCategoryId(Long categoryId);

    @Query("SELECT p FROM Product p JOIN FETCH p.category WHERE p.id = :id")
    Optional<Product> findByIdWithCategory(Long id);

    @Query(value = """
        SELECT c.name AS categoryName,
               COUNT(p.id) AS totalProducts
        FROM products p
        JOIN categories c ON p.category_id = c.id
        GROUP BY c.name
        """, nativeQuery = true)
    List<CategoryProductCount> countProductByCategory();

}
