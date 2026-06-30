package com.example.puzzlestore.dto;

import com.example.puzzlestore.entity.Category;
import com.example.puzzlestore.entity.Difficulty;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductForm {

    @NotBlank(message = "Product code is required")
    private String productCode;

    @NotBlank(message = "Product name is required")
    private String name;

    @NotNull(message = "Manufacturer is required")
    private Long manufacturerId;

    @NotNull(message = "Number of pieces is required")
    @Min(value = 1, message = "Pieces must be at least 1")
    private Integer numberOfPieces;

    @NotNull(message = "Difficulty is required")
    private Difficulty difficulty;

    @NotNull(message = "Category is required")
    private Category category;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    private BigDecimal price;

    @NotBlank(message = "Short description is required")
    private String shortDescription;

    @NotBlank(message = "Long description is required")
    private String longDescription;

}
