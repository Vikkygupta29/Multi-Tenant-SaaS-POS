package com.pos.system.controller;

import com.pos.system.payload.dto.RefundDto;
import com.pos.system.payload.response.ApiResponse;
import com.pos.system.service.RefundService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/refunds")
@RequiredArgsConstructor
public class RefundController {

    private final RefundService refundService;


    @PostMapping
    public ResponseEntity<RefundDto> create(@RequestBody RefundDto refundDto) throws Exception {

        return ResponseEntity.ok(refundService.
                createRefund(refundDto));

    }
    @GetMapping("/all")
    public ResponseEntity<List<RefundDto>> getAllRefunds() throws Exception {
         return ResponseEntity.ok(refundService.
                 getAllRefunds());
    }

    @GetMapping("/cashier/{cashierId}")
    public ResponseEntity<List<RefundDto>> getRefundByCashier(
            @PathVariable Long cashierId
    ) throws Exception {

        return ResponseEntity.ok(refundService.getRefundByCashier(cashierId));

    }

    @GetMapping("/shift/{shiftReportId}")
    public ResponseEntity<List<RefundDto>> getRefundByShiftReport(
            @PathVariable Long shiftReportId
    ) throws Exception {
         return ResponseEntity.ok(refundService.getRefundByShiftReport(shiftReportId));
    }

    @GetMapping("/date/range/{cashierId}")
    public ResponseEntity<List<RefundDto>> getRefundByCashierAndDateRange(
            @PathVariable Long cashierId,
            @RequestParam @DateTimeFormat (iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat (iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) throws Exception {
        return  ResponseEntity.ok(refundService.getRefundByCashierAndDateRange(
                cashierId, startDate, endDate
        ));
    }

    @GetMapping("/branch/{branchId}")
    public ResponseEntity<List<RefundDto>> getRefundByBranch(
            @PathVariable Long branchId
    ) throws Exception {

        return ResponseEntity.ok(refundService.getRefundByBranch(branchId));

    }

    @GetMapping("/{id}")
    public ResponseEntity<RefundDto> getRefundById(
            @PathVariable Long id
    ) throws Exception {

        return ResponseEntity.ok(refundService.getRefundById(id));

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteRefund(
            @PathVariable Long id
    ) throws Exception {

       refundService.deleteRefund(id);
       ApiResponse apiResponse= new ApiResponse();
       apiResponse.setMessage("refund deleted successfully");

       return ResponseEntity.ok(apiResponse);

    }







}
