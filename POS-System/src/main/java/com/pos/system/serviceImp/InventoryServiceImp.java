package com.pos.system.serviceImp;

import com.pos.system.mapper.InventoryMapper;
import com.pos.system.modal.Branch;
import com.pos.system.modal.Inventory;
import com.pos.system.modal.Product;
import com.pos.system.payload.dto.InventoryDto;
import com.pos.system.repository.BranchRepository;
import com.pos.system.repository.InventoryRepository;
import com.pos.system.repository.ProductRepository;
import com.pos.system.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.expression.ExpressionException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.data.jpa.domain.AbstractPersistable_.id;

@Service
@RequiredArgsConstructor
public class InventoryServiceImp implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final BranchRepository branchRepository;
    private final ProductRepository productRepository;


    @Override
    public InventoryDto createInventory(InventoryDto inventoryDto) throws Exception {

        Branch branch = branchRepository.findById(inventoryDto.getBranchId()).orElseThrow(
                ()-> new Exception("branch not exist...")
        );

        Product product = productRepository.findById(inventoryDto.getProductId()).orElseThrow(
                ()-> new Exception("product not exist...")
        );

        Inventory inventory = InventoryMapper.toEntity(inventoryDto,branch,product);
        Inventory savedInventory= inventoryRepository.save(inventory);
        return InventoryMapper.toDTO(savedInventory);
    }

    @Override
    public InventoryDto updateInventory(Long id,InventoryDto inventoryDto) throws Exception {

       Inventory inventory = inventoryRepository.findById(id).orElseThrow(
               ()-> new Exception("inventory not found..")
       );

       inventory.setQuantity(inventoryDto.getQuantity());
       Inventory updatedInventory = inventoryRepository.save(inventory);
       return InventoryMapper.toDTO(updatedInventory);

    }

    @Override
    public void deleteInventory(Long id) throws Exception {
        Inventory inventory = inventoryRepository.findById(id).orElseThrow(
                ()-> new Exception("inventory not found..")
        );

        inventoryRepository.delete(inventory);
    }

    @Override
    public InventoryDto getInventoryById(Long id) throws Exception {
        Inventory inventory = inventoryRepository.findById(id).orElseThrow(
                ()-> new Exception("inventory not found..")
        );
         return InventoryMapper.toDTO(inventory);
    }

    @Override
    public InventoryDto getInventoryByProductIdAndBranchId(Long productId, Long branchId) {
        Inventory inventory = inventoryRepository.findByProductIdAndBranchId(productId,branchId);
        return InventoryMapper.toDTO(inventory);
    }

    @Override
    public List<InventoryDto> getAllInventoryByBranchId(Long branchId) {

        List<Inventory> inventories=inventoryRepository.findByBranchId(branchId);
        return inventories.stream().map(
                InventoryMapper::toDTO).collect(Collectors.toList());

    }
}
