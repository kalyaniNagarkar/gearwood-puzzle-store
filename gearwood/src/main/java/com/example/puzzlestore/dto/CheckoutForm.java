package com.example.puzzlestore.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CheckoutForm {

    @NotBlank(message = "Shipping name is required")
    private String shippingName;

    @NotBlank(message = "Street address is required")
    private String shippingAddress;

    private String shippingAddress2;

    @NotBlank(message = "City is required")
    private String shippingCity;

    @NotBlank(message = "State is required")
    private String shippingState;

    @NotBlank(message = "ZIP code is required")
    private String shippingZip;

    @NotBlank(message = "Cardholder name is required")
    private String cardholderName;

    @NotBlank(message = "Card number is required")
    private String cardNumber;

    @NotBlank(message = "Expiration month is required")
    private String expirationMonth;

    @NotBlank(message = "Expiration year is required")
    private String expirationYear;

    @NotBlank(message = "CVV is required")
    private String cvv;
}
