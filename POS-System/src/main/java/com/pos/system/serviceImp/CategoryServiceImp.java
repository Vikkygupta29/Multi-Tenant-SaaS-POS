package com.pos.system.serviceImp;

import com.pos.system.domain.UserRole;
import com.pos.system.exceptions.UserException;
import com.pos.system.mapper.CategoryMapper;
import com.pos.system.modal.Category;
import com.pos.system.modal.Store;
import com.pos.system.modal.User;
import com.pos.system.payload.dto.CategoryDto;
import com.pos.system.repository.CategoryRepository;
import com.pos.system.repository.StoreRepository;
import com.pos.system.service.CategoryService;
import com.pos.system.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class CategoryServiceImp implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserService userService;
    private final StoreRepository storeRepository;

    @Override
    public CategoryDto createCategory(CategoryDto dto) throws Exception {
        User user = userService.getCurrentUser();

        Store store = storeRepository.findById(dto.getStoreId()).orElseThrow(
                ()-> new Exception("store not found")
        );

        Category category = Category.builder()
                .store(store)
                .name(dto.getName())
                .build();

        checkAuthority(user, category.getStore());

        return CategoryMapper.toDTO(categoryRepository.save(category));
    }

    @Override
    public List<CategoryDto> getCategoriesByStoreById(Long storeId) {
        List<Category> categories = categoryRepository.findByStoreId(storeId);
        return categories.stream().map(CategoryMapper::toDTO).collect(Collectors.toList());
    }

    @Override
    public CategoryDto updateCategory(Long id, CategoryDto dto) throws Exception {
        Category category =  categoryRepository.findById(id).orElseThrow(
                ()-> new Exception("category not found")
        );

        User user = userService.getCurrentUser();
        category.setName(dto.getName());
        checkAuthority(user, category.getStore());
        return CategoryMapper.toDTO(categoryRepository.save(category));

    }

    @Override
    public void deleteCategory(Long id) throws Exception {
        Category category =  categoryRepository.findById(id).orElseThrow(
                ()-> new Exception("category not found")
        );

        User user = userService.getCurrentUser();

        checkAuthority(user, category.getStore());

        categoryRepository.delete(category);
    }

//    private void checkAuthority(User user, Store store) throws Exception {
//        boolean isAdmin = user.getRole().equals(UserRole.ROLE_STORE_ADMIN);
//        boolean isManager = user.getRole().equals(UserRole.ROLE_STORE_MANAGER);
//        boolean isSameStore = user.equals(store.getStoreAdmin());
//
//        if(!(isAdmin && isSameStore) && !isManager){
//            throw new Exception("you don't have permission to manage this category");
//        }
//
//
//    }


    private void checkAuthority(User user, Store store) throws Exception {
        System.out.println("===== AUTH CHECK =====");
        System.out.println("Logged User ID   : " + user.getId());
        System.out.println("Logged User Role : " + user.getRole());

        if (store.getStoreAdmin() == null) {
            throw new Exception("Store admin not found");
        }

        if (user.getRole() != UserRole.ROLE_STORE_ADMIN ||
                !user.getId().equals(store.getStoreAdmin().getId())) {

            throw new Exception("You don't have permission to manage this category");
        }
    }





}
