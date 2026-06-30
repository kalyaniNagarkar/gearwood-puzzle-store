package com.example.puzzlestore.controller;

import com.example.puzzlestore.entity.CartItem;
import com.example.puzzlestore.entity.Product;
import com.example.puzzlestore.entity.User;
import com.example.puzzlestore.repository.UserRepository;
import com.example.puzzlestore.service.CartService;
import com.example.puzzlestore.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/cart")
public class CartController extends BaseController {

    private final CartService cartService;
    private final ProductService productService;

    public CartController(UserRepository userRepository, CartService cartService, ProductService productService) {
        super(userRepository);
        this.cartService = cartService;
        this.productService = productService;
    }

    @GetMapping
    public String viewCart(Model model) {
        User user = requireCurrentUser();
        List<CartItem> items = cartService.getCartItems(user);

        BigDecimal subtotal = cartService.calculateSubtotal(items);
        BigDecimal shipping = cartService.calculateShipping(subtotal);
        BigDecimal tax = cartService.calculateTax(subtotal);
        BigDecimal total = cartService.calculateTotal(subtotal, tax, shipping);

        model.addAttribute("cartItems", items);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("shipping", shipping);
        model.addAttribute("tax", tax);
        model.addAttribute("total", total);
        model.addAttribute("freeShipping", cartService.isFreeShipping(subtotal));
        model.addAttribute("cartCount", cartService.getCartItemCount(user));

        return "cart/view";
    }

    @PostMapping("/add")
    public String addToCart(@RequestParam Long productId,
                             @RequestParam(defaultValue = "1") int quantity,
                             RedirectAttributes redirectAttributes) {
        User user = requireCurrentUser();

        Optional<Product> productOpt = productService.findById(productId);
        if (productOpt.isEmpty() || !productOpt.get().isActive()) {
            redirectAttributes.addFlashAttribute("error", "Product is not available.");
            return "redirect:/products";
        }

        if (quantity < 1) quantity = 1;
        cartService.addToCart(user, productOpt.get(), quantity);
        redirectAttributes.addFlashAttribute("success", "Item added to cart!");
        return "redirect:/products/" + productId;
    }

    @PostMapping("/update")
    public String updateCart(@RequestParam Long cartItemId,
                              @RequestParam int quantity,
                              RedirectAttributes redirectAttributes) {
        User user = requireCurrentUser();
        cartService.updateQuantity(user, cartItemId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String removeFromCart(@RequestParam Long cartItemId) {
        User user = requireCurrentUser();
        cartService.removeItem(user, cartItemId);
        return "redirect:/cart";
    }
}
