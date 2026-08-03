package com.pos.system.controller;


import com.pos.system.exceptions.UserException;
import com.pos.system.payload.dto.BranchDto;
import com.pos.system.payload.response.ApiResponse;
import com.pos.system.service.BranchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/branches")
public class BranchController {

    private final BranchService branchService;

    @PostMapping
    public ResponseEntity<BranchDto> createBranch(@RequestBody BranchDto branchDto) throws UserException {
         BranchDto createdBranch = branchService.
                 createBranch(branchDto);
         return ResponseEntity.ok(createdBranch);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BranchDto> getBranchById(
            @PathVariable Long id
    ) throws Exception {
        BranchDto existingBranch = branchService.

                getBranchById(id);
        return ResponseEntity.ok(existingBranch);
    }

    @GetMapping("/store/{storeId}")
    public ResponseEntity<List<BranchDto>> getAllBranchesByStoreId(
            @PathVariable Long storeId
    ) throws Exception {
        List<BranchDto> existingBranch = branchService.

                getAllBranchesByStoreId(storeId);
        return ResponseEntity.ok(existingBranch);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BranchDto> updateBranch(
            @PathVariable Long id,
            @RequestBody BranchDto branchDto
    ) throws Exception {
        BranchDto existingBranch = branchService.
                updateBranch(id,branchDto);
        return ResponseEntity.ok(existingBranch);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteBranchById(
            @PathVariable Long id
    ) throws Exception {
        branchService.deleteBranch(id);
        ApiResponse apiResponse = new ApiResponse();
        apiResponse.setMessage("branch deleted successfully");
        return ResponseEntity.ok(apiResponse);
    }





}
