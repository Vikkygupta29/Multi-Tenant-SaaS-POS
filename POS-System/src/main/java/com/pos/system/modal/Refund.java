package com.pos.system.modal;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.pos.system.domain.PaymentType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Refund {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private Order order;

    private String reason;

    private Double amount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    private ShiftReport shiftReport;

    @ManyToOne(fetch = FetchType.LAZY)
    private User cashier;

    @ManyToOne(fetch = FetchType.LAZY)
    private Branch branch;

    @PrePersist
    protected void onCreate(){

        createdAt = LocalDateTime.now();
    }

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentType paymentType;
    private LocalDateTime createdAt;
}
