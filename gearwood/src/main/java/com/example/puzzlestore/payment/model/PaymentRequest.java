package com.example.puzzlestore.payment.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public class PaymentRequest {

    private String cardholderName;
    private String cardNumber;
    private String expirationMonth;
    private String expirationYear;
    private String cvv;
    private BigDecimal amount;

    public PaymentRequest(String cardholderName, String cardNumber,
                          String expirationMonth, String expirationYear,
                          String cvv, BigDecimal amount) {
        this.cardholderName = cardholderName;
        this.cardNumber = cardNumber;
        this.expirationMonth = expirationMonth;
        this.expirationYear = expirationYear;
        this.cvv = cvv;
        this.amount = amount;
    }
}
