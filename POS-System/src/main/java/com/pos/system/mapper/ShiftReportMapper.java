package com.pos.system.mapper;

import com.pos.system.modal.Order;
import com.pos.system.modal.ShiftReport;
import com.pos.system.payload.dto.OrderDto;
import com.pos.system.payload.dto.ShiftReportDto;

import java.util.List;
import java.util.stream.Collectors;

public class ShiftReportMapper {

    public static ShiftReportDto toDTO(ShiftReport shiftReport) {

        return ShiftReportDto.builder()
                .id(shiftReport.getId())
                .shiftStart(shiftReport.getShiftStart())
                .shiftEnd(shiftReport.getShiftEnd())
                .totalSales(shiftReport.getTotalSales())
                .totalRefunds(shiftReport.getTotalRefunds())
                .netSale(shiftReport.getNetSale())
                .totalOrders(shiftReport.getTotalOrders())

                // Cashier
                .cashier(
                        shiftReport.getCashier() != null
                                ? UserMapper.toDTO(shiftReport.getCashier())
                                : null
                )
                .cashierId(
                        shiftReport.getCashier() != null
                                ? shiftReport.getCashier().getId()
                                : null
                )

                // Branch
                .branch(
                        shiftReport.getBranch() != null
                                ? BranchMapper.toDTO(shiftReport.getBranch())
                                : null
                )
                .branchId(
                        shiftReport.getBranch() != null
                                ? shiftReport.getBranch().getId()
                                : null
                )

                // Payment Summary
                .paymentSummaries(shiftReport.getPaymentSummaries())

                // Top Selling Products
                .topSellingProducts(
                        shiftReport.getTopSellingProducts() != null
                                ? shiftReport.getTopSellingProducts()
                                .stream()
                                .map(ProductMapper::toDTO)
                                .collect(Collectors.toList())
                                : null
                )

                // Recent Orders
                .recentOrders(mapOrders(shiftReport.getRecentOrders()))

                // Refunds
                .refunds(
                        shiftReport.getRefunds() != null
                                ? shiftReport.getRefunds()
                                .stream()
                                .map(RefundMapper::toDTO)
                                .collect(Collectors.toList())
                                : null
                )

                .build();
    }

    private static List<OrderDto> mapOrders(List<Order> recentOrders) {

        if (recentOrders == null || recentOrders.isEmpty()) {
            return List.of();
        }

        return recentOrders.stream()
                .map(OrderMapper::toDTO)
                .collect(Collectors.toList());
    }
}