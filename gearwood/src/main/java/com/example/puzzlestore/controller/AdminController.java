package com.example.puzzlestore.controller;

import com.example.puzzlestore.dto.ProductForm;
import com.example.puzzlestore.entity.*;
import com.example.puzzlestore.repository.ManufacturerRepository;
import com.example.puzzlestore.repository.UserRepository;
import com.example.puzzlestore.service.CartService;
import com.example.puzzlestore.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin/products")
public class AdminController extends BaseController {

    private final ProductService productService;
    private final ManufacturerRepository manufacturerRepository;
    private final CartService cartService;

    public AdminController(UserRepository userRepository, ProductService productService,
                            ManufacturerRepository manufacturerRepository, CartService cartService) {
        super(userRepository);
        this.productService = productService;
        this.manufacturerRepository = manufacturerRepository;
        this.cartService = cartService;
    }

    @GetMapping("/new")
    public String newProductForm(Model model) {
        User user = requireCurrentUser();
        model.addAttribute("productForm", new ProductForm());
        model.addAttribute("manufacturers", manufacturerRepository.findAll());
        model.addAttribute("categories", Category.values());
        model.addAttribute("difficulties", Difficulty.values());
        model.addAttribute("cartCount", cartService.getCartItemCount(user));
        model.addAttribute("formAction", "/admin/products/new");
        return "admin/product-form";
    }

    @PostMapping("/new")
    public String createProduct(@Valid @ModelAttribute("productForm") ProductForm form,
                                 BindingResult result,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (productService.productCodeExists(form.getProductCode())) {
            result.rejectValue("productCode", "error.form", "Product code already exists.");
        }

        if (result.hasErrors()) {
            model.addAttribute("manufacturers", manufacturerRepository.findAll());
            model.addAttribute("categories", Category.values());
            model.addAttribute("difficulties", Difficulty.values());
            return "admin/product-form";
        }

        Manufacturer mfr = manufacturerRepository.findById(form.getManufacturerId())
                .orElseThrow(() -> new RuntimeException("Manufacturer not found"));

        productService.createProduct(
                form.getProductCode(), form.getName(), mfr,
                form.getNumberOfPieces(), form.getDifficulty(), form.getCategory(),
                form.getPrice(), form.getShortDescription(), form.getLongDescription()
        );

        redirectAttributes.addFlashAttribute("success", "Product created successfully.");
        return "redirect:/products";
    }

    @GetMapping("/{id}/edit")
    public String editProductForm(@PathVariable Long id, Model model) {
        User user = requireCurrentUser();
        Product product = productService.findById(id).orElse(null);
        if (product == null) return "redirect:/products";

        ProductForm form = new ProductForm();
        form.setProductCode(product.getProductCode());
        form.setName(product.getName());
        form.setManufacturerId(product.getManufacturer().getId());
        form.setNumberOfPieces(product.getNumberOfPieces());
        form.setDifficulty(product.getDifficulty());
        form.setCategory(product.getCategory());
        form.setPrice(product.getPrice());
        form.setShortDescription(product.getShortDescription());
        form.setLongDescription(product.getLongDescription());

        model.addAttribute("productForm", form);
        model.addAttribute("product", product);
        model.addAttribute("manufacturers", manufacturerRepository.findAll());
        model.addAttribute("categories", Category.values());
        model.addAttribute("difficulties", Difficulty.values());
        model.addAttribute("cartCount", cartService.getCartItemCount(user));
        model.addAttribute("formAction", "/admin/products/" + id + "/edit");
        return "admin/product-form";
    }

    @PostMapping("/{id}/edit")
    public String updateProduct(@PathVariable Long id,
                                 @Valid @ModelAttribute("productForm") ProductForm form,
                                 BindingResult result,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        Product product = productService.findById(id).orElse(null);
        if (product == null) return "redirect:/products";

        // Only check code uniqueness if it changed
        if (!product.getProductCode().equals(form.getProductCode()) &&
            productService.productCodeExists(form.getProductCode())) {
            result.rejectValue("productCode", "error.form", "Product code already exists.");
        }

        if (result.hasErrors()) {
            model.addAttribute("product", product);
            model.addAttribute("manufacturers", manufacturerRepository.findAll());
            model.addAttribute("categories", Category.values());
            model.addAttribute("difficulties", Difficulty.values());
            return "admin/product-form";
        }

        Manufacturer mfr = manufacturerRepository.findById(form.getManufacturerId())
                .orElseThrow(() -> new RuntimeException("Manufacturer not found"));

        product.setProductCode(form.getProductCode());
        product.setName(form.getName());
        product.setManufacturer(mfr);
        product.setNumberOfPieces(form.getNumberOfPieces());
        product.setDifficulty(form.getDifficulty());
        product.setCategory(form.getCategory());
        product.setPrice(form.getPrice());
        product.setShortDescription(form.getShortDescription());
        product.setLongDescription(form.getLongDescription());

        productService.save(product);
        redirectAttributes.addFlashAttribute("success", "Product updated successfully.");
        return "redirect:/products/" + id;
    }

    @PostMapping("/{id}/activate")
    public String activateProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.findById(id).ifPresent(productService::activate);
        redirectAttributes.addFlashAttribute("success", "Product activated.");
        return "redirect:/products/" + id;
    }

    @PostMapping("/{id}/deactivate")
    public String deactivateProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.findById(id).ifPresent(productService::deactivate);
        redirectAttributes.addFlashAttribute("success", "Product deactivated.");
        return "redirect:/products/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Product> productOpt = productService.findById(id);
        if (productOpt.isEmpty()) return "redirect:/products";

        boolean deleted = productService.deleteProduct(productOpt.get());
        if (deleted) {
            redirectAttributes.addFlashAttribute("success", "Product deleted.");
            return "redirect:/products";
        } else {
            redirectAttributes.addFlashAttribute("warning", "Product is associated with orders or carts and cannot be deleted. It has been deactivated instead.");
            return "redirect:/products/" + id;
        }
    }
}
