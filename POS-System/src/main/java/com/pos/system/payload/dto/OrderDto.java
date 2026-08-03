package com.pos.system.payload.dto;

import com.pos.system.domain.PaymentType;
import com.pos.system.modal.Branch;
import com.pos.system.modal.Customer;
import com.pos.system.modal.User;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderDto {

    private Long id;

    private Double totalAmount;

    private Long branchId;

    private Long customerId;

    private LocalDateTime createdAt;

    private BranchDto branch;

    private UserDto cashier;

    private Customer customer;
    private PaymentType paymentType;

    private List<OrderItemDto> items;

}
