package com.example.puzzlestore.controller;

import com.example.puzzlestore.dto.CheckoutForm;
import com.example.puzzlestore.entity.CartItem;
import com.example.puzzlestore.entity.Order;
import com.example.puzzlestore.entity.User;
import com.example.puzzlestore.repository.UserRepository;
import com.example.puzzlestore.service.CartService;
import com.example.puzzlestore.service.CheckoutService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/checkout")
public class CheckoutController extends BaseController {

    private final CartService cartService;
    private final CheckoutService checkoutService;

    public CheckoutController(UserRepository userRepository, CartService cartService, CheckoutService checkoutService) {
        super(userRepository);
        this.cartService = cartService;
        this.checkoutService = checkoutService;
    }

    @GetMapping
    public String checkoutPage(Model model) {
        User user = requireCurrentUser();
        List<CartItem> items = cartService.getCartItems(user);

        if (items.isEmpty()) {
            return "redirect:/cart";
        }

        BigDecimal subtotal = cartService.calculateSubtotal(items);
        BigDecimal shipping = cartService.calculateShipping(subtotal);
        BigDecimal tax = cartService.calculateTax(subtotal);
        BigDecimal total = cartService.calculateTotal(subtotal, tax, shipping);

        model.addAttribute("checkoutForm", new CheckoutForm());
        model.addAttribute("cartItems", items);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("shipping", shipping);
        model.addAttribute("tax", tax);
        model.addAttribute("total", total);
        model.addAttribute("freeShipping", cartService.isFreeShipping(subtotal));
        model.addAttribute("cartCount", cartService.getCartItemCount(user));

        return "checkout/checkout";
    }

    @PostMapping
    public String processCheckout(@Valid @ModelAttribute("checkoutForm") CheckoutForm form,
                                   BindingResult result,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        User user = requireCurrentUser();
        List<CartItem> items = cartService.getCartItems(user);

        if (result.hasErrors()) {
            BigDecimal subtotal = cartService.calculateSubtotal(items);
            model.addAttribute("cartItems", items);
            model.addAttribute("subtotal", subtotal);
            model.addAttribute("shipping", cartService.calculateShipping(subtotal));
            model.addAttribute("tax", cartService.calculateTax(subtotal));
            model.addAttribute("total", cartService.calculateTotal(subtotal, cartService.calculateTax(subtotal), cartService.calculateShipping(subtotal)));
            model.addAttribute("freeShipping", cartService.isFreeShipping(subtotal));
            model.addAttribute("cartCount", cartService.getCartItemCount(user));
            return "checkout/checkout";
        }

        try {
            Order order = checkoutService.checkout(user, form);
            return "redirect:/checkout/success/" + order.getOrderNumber();
        } catch (IllegalStateException e) {
            BigDecimal subtotal = cartService.calculateSubtotal(items);
            model.addAttribute("cartItems", items);
            model.addAttribute("subtotal", subtotal);
            model.addAttribute("shipping", cartService.calculateShipping(subtotal));
            model.addAttribute("tax", cartService.calculateTax(subtotal));
            model.addAttribute("total", cartService.calculateTotal(subtotal, cartService.calculateTax(subtotal), cartService.calculateShipping(subtotal)));
            model.addAttribute("freeShipping", cartService.isFreeShipping(subtotal));
            model.addAttribute("cartCount", cartService.getCartItemCount(user));
            model.addAttribute("checkoutError", e.getMessage());
            return "checkout/checkout";
        }
    }

    @GetMapping("/success/{orderNumber}")
    public String checkoutSuccess(@PathVariable String orderNumber, Model model) {
        model.addAttribute("orderNumber", orderNumber);
        return "checkout/success";
    }
}
