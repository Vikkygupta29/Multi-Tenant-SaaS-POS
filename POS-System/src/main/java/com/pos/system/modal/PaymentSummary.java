package com.pos.system.modal;


import com.pos.system.domain.PaymentType;
import lombok.Data;

@Data
public class PaymentSummary {


    private PaymentType paymentType;
    private Double totalAmount;
    private double percentage;
    private int transactionCount;
}
