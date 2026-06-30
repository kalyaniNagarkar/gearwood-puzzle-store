package com.example.puzzlestore.payment.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PaymentResult {

    private PaymentStatus status;
    private String message;
    private String transactionId;

    public boolean isApproved() {
        return status == PaymentStatus.APPROVED;
    }
}
