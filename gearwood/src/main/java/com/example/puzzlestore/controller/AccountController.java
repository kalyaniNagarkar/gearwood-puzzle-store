package com.example.puzzlestore.controller;

import com.example.puzzlestore.entity.Order;
import com.example.puzzlestore.entity.User;
import com.example.puzzlestore.repository.UserRepository;
import com.example.puzzlestore.service.CartService;
import com.example.puzzlestore.service.OrderService;
import com.example.puzzlestore.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/account")
public class AccountController extends BaseController {

    private final UserService userService;
    private final OrderService orderService;
    private final CartService cartService;

    public AccountController(UserRepository userRepository, UserService userService,
                              OrderService orderService, CartService cartService) {
        super(userRepository);
        this.userService = userService;
        this.orderService = orderService;
        this.cartService = cartService;
    }

    @GetMapping
    public String accountPage(Model model) {
        User user = requireCurrentUser();
        List<Order> recentOrders = orderService.getOrdersForUser(user);
        model.addAttribute("user", user);
        model.addAttribute("recentOrders", recentOrders.stream().limit(3).toList());
        model.addAttribute("cartCount", cartService.getCartItemCount(user));
        return "account/account";
    }

    @GetMapping("/edit")
    public String editProfilePage(Model model) {
        User user = requireCurrentUser();
        model.addAttribute("user", user);
        model.addAttribute("cartCount", cartService.getCartItemCount(user));
        return "account/edit";
    }

    @PostMapping("/edit")
    public String editProfile(@RequestParam String firstName,
                               @RequestParam String lastName,
                               RedirectAttributes redirectAttributes) {
        User user = requireCurrentUser();
        if (firstName.isBlank() || lastName.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "First and last name are required.");
            return "redirect:/account/edit";
        }
        userService.updateProfile(user, firstName.trim(), lastName.trim());
        redirectAttributes.addFlashAttribute("success", "Profile updated successfully.");
        return "redirect:/account";
    }

    @GetMapping("/change-password")
    public String changePasswordPage(Model model) {
        User user = requireCurrentUser();
        model.addAttribute("cartCount", cartService.getCartItemCount(user));
        return "account/change-password";
    }

    @PostMapping("/change-password")
    public String changePassword(@RequestParam String currentPassword,
                                  @RequestParam String newPassword,
                                  @RequestParam String confirmPassword,
                                  RedirectAttributes redirectAttributes) {
        User user = requireCurrentUser();

        if (!userService.checkPassword(user, currentPassword)) {
            redirectAttributes.addFlashAttribute("error", "Current password is incorrect.");
            return "redirect:/account/change-password";
        }
        if (newPassword.length() < 6) {
            redirectAttributes.addFlashAttribute("error", "New password must be at least 6 characters.");
            return "redirect:/account/change-password";
        }
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "New passwords do not match.");
            return "redirect:/account/change-password";
        }

        userService.changePassword(user, newPassword);
        redirectAttributes.addFlashAttribute("success", "Password changed successfully.");
        return "redirect:/account";
    }

    @GetMapping("/orders")
    public String orderHistory(Model model) {
        User user = requireCurrentUser();
        List<Order> orders = orderService.getOrdersForUser(user);
        model.addAttribute("orders", orders);
        model.addAttribute("user", user);
        model.addAttribute("cartCount", cartService.getCartItemCount(user));
        return "order/history";
    }

    @GetMapping("/orders/{orderNumber}")
    public String orderDetail(@PathVariable String orderNumber, Model model) {
        User user = requireCurrentUser();
        Optional<Order> orderOpt = orderService.findByOrderNumberAndUser(orderNumber, user);
        if (orderOpt.isEmpty()) {
            return "redirect:/account/orders";
        }
        model.addAttribute("order", orderOpt.get());
        model.addAttribute("cartCount", cartService.getCartItemCount(user));
        return "order/detail";
    }
}
