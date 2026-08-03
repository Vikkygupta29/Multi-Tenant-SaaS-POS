package com.pos.system.mapper;

import com.pos.system.modal.Category;
import com.pos.system.payload.dto.CategoryDto;


public class CategoryMapper {
    public static CategoryDto toDTO(Category category) {

        return CategoryDto.builder()
                .id(category.getId())
                .name(category.getName())
                .storeId(category.getStore()!=null?category.getStore().getId():null)
                .build();
    }
}
