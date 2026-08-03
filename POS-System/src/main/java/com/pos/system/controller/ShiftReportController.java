package com.pos.system.controller;


import com.pos.system.payload.dto.ShiftReportDto;
import com.pos.system.service.ShiftReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/shift-reports")
@RequiredArgsConstructor
public class ShiftReportController {

   private final ShiftReportService service;

   @PostMapping("/start")
   public ResponseEntity<ShiftReportDto> startShift() throws Exception {
      return ResponseEntity.ok(service.
              startShift());
   }

    @PatchMapping("/end")
    public ResponseEntity<ShiftReportDto> endShift() throws Exception {
        return ResponseEntity.ok(service.
                endShift(null,null));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShiftReportDto> getShiftReportById(@PathVariable Long id) throws Exception {
        return ResponseEntity.ok(service.
                getShiftReportById(id));
    }

    @GetMapping("/all-reports")
    public ResponseEntity<List<ShiftReportDto>> getAllShiftReports() throws Exception {
        return ResponseEntity.ok(service.getAllShiftReports());
    }

    @GetMapping("/branch/{branchId}")
    public ResponseEntity<List<ShiftReportDto>> getShiftReportsByBranchId(@PathVariable Long branchId) throws Exception {
        return ResponseEntity.ok(service.getShiftReportsByBranchId(branchId));
    }


    @GetMapping("/cashier/{cashierId}")
    public ResponseEntity<List<ShiftReportDto>> getShiftReportsByCashierId(@PathVariable Long cashierId) throws Exception {
        return ResponseEntity.ok(service.getShiftReportsByCashierId(cashierId));
    }

    @GetMapping("/current")
    public ResponseEntity<ShiftReportDto> getCurrentShiftProgress() throws Exception {
        return ResponseEntity.ok(service.getCurrentShiftProgress(null));
    }

    @GetMapping("/cashier/{cashierId}/by-date")
    public ResponseEntity<ShiftReportDto> getShiftByCashierAndDate(
            @PathVariable Long cashierId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDateTime date) throws Exception {
        return ResponseEntity.ok(service.getShiftByCashierAndDate(cashierId,date));
    }






}
