package com.pos.system.mapper;

import com.pos.system.modal.OrderItem;
import com.pos.system.payload.dto.OrderItemDto;

public class OrderItemMapper {

    public static OrderItemDto toDTO(OrderItem orderItem){
        return OrderItemDto.builder()
                .id(orderItem.getId())
                .orderId(
                        orderItem.getOrder() != null ? orderItem.getOrder().getId() : null
                )
                .productId(orderItem.getProduct().getId())

                .quantity(orderItem.getQuantity())
                .price(orderItem.getPrice())
                .product(ProductMapper.toDTO(orderItem.getProduct()))
                .build();
    }

}
