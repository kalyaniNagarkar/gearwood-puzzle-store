package com.example.puzzlestore.service;

import com.example.puzzlestore.entity.Category;
import com.example.puzzlestore.entity.Difficulty;
import com.example.puzzlestore.entity.Manufacturer;
import com.example.puzzlestore.entity.Product;
import com.example.puzzlestore.repository.CartItemRepository;
import com.example.puzzlestore.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;

    public List<Product> findActiveProducts() {
        return productRepository.findByActiveTrue();
    }

    public List<Product> findAllProducts() {
        return productRepository.findAll();
    }

    public List<Product> findActiveProductsFiltered(String keyword, Category category,
                                                     Difficulty difficulty,
                                                     BigDecimal minPrice, BigDecimal maxPrice) {
        String kw = (keyword != null && keyword.isBlank()) ? null : keyword;
        return productRepository.findActiveProductsFiltered(kw, category, difficulty, minPrice, maxPrice);
    }

    public List<Product> findAllProductsFiltered(String keyword, Category category,
                                                  Difficulty difficulty,
                                                  BigDecimal minPrice, BigDecimal maxPrice) {
        String kw = (keyword != null && keyword.isBlank()) ? null : keyword;
        return productRepository.findAllProductsFiltered(kw, category, difficulty, minPrice, maxPrice);
    }

    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    public Optional<Product> findByProductCode(String code) {
        return productRepository.findByProductCode(code);
    }

    public boolean productCodeExists(String code) {
        return productRepository.existsByProductCode(code);
    }

    public Product save(Product product) {
        return productRepository.save(product);
    }

    public Product createProduct(String productCode, String name, Manufacturer manufacturer,
                                  Integer numberOfPieces, Difficulty difficulty, Category category,
                                  BigDecimal price, String shortDescription, String longDescription) {
        Product product = new Product();
        product.setProductCode(productCode);
        product.setName(name);
        product.setManufacturer(manufacturer);
        product.setNumberOfPieces(numberOfPieces);
        product.setDifficulty(difficulty);
        product.setCategory(category);
        product.setPrice(price);
        product.setShortDescription(shortDescription);
        product.setLongDescription(longDescription);
        product.setActive(true);
        product.setAcquiredDate(LocalDate.now());
        return productRepository.save(product);
    }

    public void activate(Product product) {
        product.setActive(true);
        productRepository.save(product);
    }

    public void deactivate(Product product) {
        product.setActive(false);
        productRepository.save(product);
    }

    @Transactional
    public boolean deleteProduct(Product product) {
        boolean inOrders = productRepository.isProductInOrders(product.getId());
        boolean inCarts = productRepository.isProductInCarts(product.getId());

        if (inOrders || inCarts) {
            deactivate(product);
            return false; // can not delete, deactivate instead
        }
        // Delete associated images from static/images folder
        String imageDir = "src/main/resources/static/images/product-images/";
        for (int i = 1; i <= 9; i++) {
            String imageName = String.format("%s-%02d.jpg", product.getProductCode(), i);
            new java.io.File(imageDir + imageName).delete();
        }
        productRepository.delete(product);
        return true;
    }
}
