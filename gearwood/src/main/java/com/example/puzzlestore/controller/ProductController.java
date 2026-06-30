package com.example.puzzlestore.controller;

import com.example.puzzlestore.entity.*;
import com.example.puzzlestore.repository.UserRepository;
import com.example.puzzlestore.service.CartService;
import com.example.puzzlestore.service.ImageService;
import com.example.puzzlestore.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/products")
public class ProductController extends BaseController {

    private final ProductService productService;
    private final CartService cartService;
    private final ImageService imageService;

    public ProductController(UserRepository userRepository, ProductService productService,
                              CartService cartService, ImageService imageService) {
        super(userRepository);
        this.productService = productService;
        this.cartService = cartService;
        this.imageService = imageService;
    }

    @GetMapping
    public String listProducts(@RequestParam(required = false) String keyword,
                               @RequestParam(required = false) Category category,
                               @RequestParam(required = false) Difficulty difficulty,
                               @RequestParam(required = false) BigDecimal minPrice,
                               @RequestParam(required = false) BigDecimal maxPrice,
                               Model model, Authentication auth) {

        boolean isAdmin = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        List<Product> products;
        if (isAdmin) {
            products = productService.findAllProductsFiltered(keyword, category, difficulty, minPrice, maxPrice);
        } else {
            products = productService.findActiveProductsFiltered(keyword, category, difficulty, minPrice, maxPrice);
        }

        model.addAttribute("products", products);
        model.addAttribute("productCount", products.size());
        model.addAttribute("categories", Category.values());
        model.addAttribute("difficulties", Difficulty.values());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("selectedDifficulty", difficulty);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("isAdmin", isAdmin);

        return "product/list";
    }

    @GetMapping("/{id}")
    public String productDetail(@PathVariable Long id, Model model, Authentication auth) {
        boolean isAdmin = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        Optional<Product> productOpt = productService.findById(id);
        if (productOpt.isEmpty()) {
            return "redirect:/products";
        }

        Product product = productOpt.get();

        // Non-admins cannot see inactive products
        if (!product.isActive() && !isAdmin) {
            return "error/inactive";
        }

        List<String> images = imageService.getProductImages(product.getProductCode());

        model.addAttribute("product", product);
        model.addAttribute("images", images);
        model.addAttribute("isAdmin", isAdmin);

        // Cart item count for nav badge
        getCurrentUser().ifPresent(u -> {
            model.addAttribute("cartCount", cartService.getCartItemCount(u));
        });

        return "product/detail";
    }
}
