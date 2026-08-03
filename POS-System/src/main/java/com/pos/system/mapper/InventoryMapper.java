package com.pos.system.mapper;

import com.pos.system.modal.Branch;
import com.pos.system.modal.Inventory;
import com.pos.system.modal.Product;
import com.pos.system.payload.dto.InventoryDto;

public class InventoryMapper {

    public static InventoryDto toDTO(Inventory inventory){
        return InventoryDto.builder()
                .id(inventory.getId())
                .branchId(inventory.getBranch().getId())
                .product(ProductMapper.toDTO(inventory.getProduct()))
                .productId(inventory.getProduct().getId())
                .quantity(inventory.getQuantity())
                .build();
    }


    public static Inventory toEntity(InventoryDto inventoryDto,
                                     Branch branch,
                                     Product product){
        return Inventory.builder()
                .branch(branch)
                .product(product)
                .quantity(inventoryDto.getQuantity())
                .build();
    }
}
