package com.pos.system.mapper;

import com.pos.system.modal.Category;
import com.pos.system.modal.Product;
import com.pos.system.modal.Store;
import com.pos.system.payload.dto.ProductDto;

public class ProductMapper {

public static ProductDto toDTO(Product product){
       return ProductDto.builder()
               .id(product.getId())
               .name(product.getName())
               .sku(product.getSku())
               .description(product.getDescription())
               .mrp(product.getMrp())
               .category(CategoryMapper.toDTO(product.getCategory()))
               .sellingPrice(product.getSellingPrice())
               .brand(product.getBrand())
               .storeId(product.getStore()!=null?product.getStore().getId():null)
               .image(product.getImage())
               .createdAt(product.getCreatedAt())
               .updatedAt(product.getUpdatedAt())
               .build();

    }

    public static Product toEntity(ProductDto productDto, Store store, Category category){
       return Product.builder()
               .name(productDto.getName())
               .sku(productDto.getSku())
               .store(store)
               .category(category)
               .description(productDto.getDescription())
               .mrp(productDto.getMrp())
               .sellingPrice(productDto.getSellingPrice())
               .brand(productDto.getBrand())
               .build();
    }

}
