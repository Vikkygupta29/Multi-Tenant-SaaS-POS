package com.pos.system.mapper;

import com.pos.system.modal.Refund;
import com.pos.system.payload.dto.RefundDto;

public class RefundMapper {


    public static RefundDto toDTO(Refund refund){

        return RefundDto.builder()
                .id(refund.getId())
                .orderId(refund.getOrder().getId())
                .reason(refund.getReason())
                .amount(refund.getAmount())
                .cashierName(refund.getCashier().getFullName())
                .branchId(refund.getBranch().getId())
                .shiftReportId(refund.getShiftReport()!=null ? refund.getShiftReport().getId():null)
                .paymentType(refund.getPaymentType())
                .createdAt(refund.getCreatedAt())
                .build();


    }
}
