package com.example.puzzlestore.controller;

import com.example.puzzlestore.dto.RegistrationForm;
import com.example.puzzlestore.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registrationForm", new RegistrationForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registrationForm") RegistrationForm form,
                           BindingResult result,
                           RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "register";
        }
        if (!form.passwordsMatch()) {
            result.rejectValue("confirmPassword", "error.form", "Passwords do not match.");
            return "register";
        }
        if (userService.emailExists(form.getEmail())) {
            result.rejectValue("email", "error.form", "An account with this email already exists.");
            return "register";
        }

        userService.registerUser(form.getFirstName(), form.getLastName(), form.getEmail(), form.getPassword());
        redirectAttributes.addFlashAttribute("success", "Account created! Please log in.");
        return "redirect:/login";
    }
}
