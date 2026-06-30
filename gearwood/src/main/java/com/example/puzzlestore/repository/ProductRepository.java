package com.example.puzzlestore.repository;

import com.example.puzzlestore.entity.Category;
import com.example.puzzlestore.entity.Difficulty;
import com.example.puzzlestore.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByProductCode(String productCode);

    boolean existsByProductCode(String productCode);

    List<Product> findByActiveTrue();

    List<Product> findAll();

    @Query("SELECT p FROM Product p WHERE p.active = true " +
           "AND (:keyword IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:category IS NULL OR p.category = :category) " +
           "AND (:difficulty IS NULL OR p.difficulty = :difficulty) " +
           "AND (:minPrice IS NULL OR p.price >= :minPrice) " +
           "AND (:maxPrice IS NULL OR p.price <= :maxPrice)")
    List<Product> findActiveProductsFiltered(
            @Param("keyword") String keyword,
            @Param("category") Category category,
            @Param("difficulty") Difficulty difficulty,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice);

    @Query("SELECT p FROM Product p WHERE " +
           "(:keyword IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:category IS NULL OR p.category = :category) " +
           "AND (:difficulty IS NULL OR p.difficulty = :difficulty) " +
           "AND (:minPrice IS NULL OR p.price >= :minPrice) " +
           "AND (:maxPrice IS NULL OR p.price <= :maxPrice)")
    List<Product> findAllProductsFiltered(
            @Param("keyword") String keyword,
            @Param("category") Category category,
            @Param("difficulty") Difficulty difficulty,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice);

    //boolean existsByIdAndOrderItems_IsNotNull(Long id);

    @Query("SELECT COUNT(oi) > 0 FROM OrderItem oi WHERE oi.product.id = :productId")
    boolean isProductInOrders(@Param("productId") Long productId);

    @Query("SELECT COUNT(ci) > 0 FROM CartItem ci WHERE ci.product.id = :productId")
    boolean isProductInCarts(@Param("productId") Long productId);
}
