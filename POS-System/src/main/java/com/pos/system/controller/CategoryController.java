package com.pos.system.controller;


import com.pos.system.payload.dto.CategoryDto;
import com.pos.system.payload.response.ApiResponse;
import com.pos.system.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/categories")
public class CategoryController {

   private final CategoryService categoryService;


   @PostMapping
   public ResponseEntity<CategoryDto> createCategory(
           @RequestBody CategoryDto categoryDto
   ) throws Exception {
       return ResponseEntity.ok(categoryService.
               createCategory(categoryDto));
   }

   @GetMapping("/store/{storeId}")
   public ResponseEntity<List<CategoryDto>> getCategoriesByStoreId(
           @PathVariable Long storeId
   ) throws Exception {
      return ResponseEntity.ok(categoryService.
              getCategoriesByStoreById(storeId));
   }

   @PutMapping("/{id}")
   public ResponseEntity<CategoryDto> updateCategory(
           @RequestBody CategoryDto categoryDto,
           @PathVariable Long id
   ) throws Exception {
      return ResponseEntity.ok(categoryService.
              updateCategory(id,categoryDto));
   }

   @DeleteMapping("/{Id}")
   public ResponseEntity<ApiResponse> deleteCategory(
           @RequestBody CategoryDto categoryDto,
           @PathVariable Long id
   ) throws Exception {

      categoryService.
              updateCategory(id,categoryDto);
      ApiResponse apiResponse =  new ApiResponse();
      apiResponse.setMessage("category deleted successfully");
      return ResponseEntity.ok(apiResponse);
   }


}
