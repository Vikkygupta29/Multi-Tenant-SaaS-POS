package com.pos.system.payload.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InventoryDto {


    private Long id;

    private ProductDto product;
    private Long branchId;
    private Long productId;
    private BranchDto branch;

    private Integer quantity;


    private LocalDateTime lastUpdate;
}
