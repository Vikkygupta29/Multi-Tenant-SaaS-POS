package com.pos.system.serviceImp;

import com.pos.system.mapper.RefundMapper;
import com.pos.system.modal.*;
import com.pos.system.payload.dto.RefundDto;
import com.pos.system.repository.OrderRepository;
import com.pos.system.repository.RefundRepository;
import com.pos.system.repository.ShiftReportRepository;
import com.pos.system.service.RefundService;
import com.pos.system.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class RefundServiceImp  implements RefundService {

    private final UserService userService;
    private final RefundRepository refundRepository;
    private final OrderRepository orderRepository;
    private final ShiftReportRepository shiftReportRepository;

    @Override
    public RefundDto createRefund(RefundDto refund) throws Exception {

        // 1. Logged-in cashier
        User currentCashier = userService.getCurrentUser();

        // 2. Validate request
        if (refund == null) {
            throw new Exception("Refund request cannot be null.");
        }

        if (refund.getOrderId() == null) {
            throw new Exception("Order ID is required.");
        }

        if (refund.getAmount() == null) {
            throw new Exception("Refund amount is required.");
        }

        if (refund.getAmount() <= 0) {
            throw new Exception("Refund amount must be greater than 0.");
        }

        if (refund.getReason() == null || refund.getReason().trim().isEmpty()) {
            throw new Exception("Refund reason is required.");
        }

        // 3. Find order
        Order order = orderRepository.findById(refund.getOrderId())
                .orElseThrow(() -> new Exception("Order not found."));

        // 4. Order validations
        if (order.getTotalAmount() == null || order.getTotalAmount() <= 0) {
            throw new Exception("Invalid order amount.");
        }

        if (refund.getAmount() > order.getTotalAmount()) {
            throw new Exception("Refund amount cannot exceed order total.");
        }

        // Optional: Don't allow refund twice
        List<Refund> existingRefunds = refundRepository.findByOrderId(order.getId());

        double alreadyRefunded = existingRefunds.stream()
                .mapToDouble(r -> r.getAmount() == null ? 0 : r.getAmount())
                .sum();

        if (alreadyRefunded + refund.getAmount() > order.getTotalAmount()) {
            throw new Exception("Refund exceeds remaining refundable amount.");
        }

        // 5. Active shift validation
        ShiftReport shiftReport = shiftReportRepository
                .findTopByCashierAndShiftEndIsNullOrderByShiftStartDesc(currentCashier)
                .orElseThrow(() ->
                        new Exception("Please start your shift before processing refunds."));

        // 6. Branch validation
        if (currentCashier.getBranch() == null) {
            throw new Exception("Cashier is not assigned to any branch.");
        }

        if (!order.getBranch().getId().equals(currentCashier.getBranch().getId())) {
            throw new Exception("Order belongs to another branch.");
        }

        // 7. Payment type validation
        if (order.getPaymentType() == null) {
            throw new Exception("Order payment type is missing.");
        }

        // 8. Create refund
        Refund createdRefund = Refund.builder()
                .order(order)
                .cashier(currentCashier)
                .branch(currentCashier.getBranch())
                .shiftReport(shiftReport)
                .paymentType(order.getPaymentType())
                .reason(refund.getReason().trim())
                .amount(refund.getAmount())
                .build();

        Refund savedRefund = refundRepository.save(createdRefund);

        return RefundMapper.toDTO(savedRefund);
    }

    @Override
    public List<RefundDto> getAllRefunds() throws Exception {
        return refundRepository.findAll().stream()
                .map(RefundMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<RefundDto> getRefundByCashier(Long cashierId) throws Exception {
        return refundRepository.findByCashierId(cashierId)
                .stream()
                .map(RefundMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<RefundDto> getRefundByShiftReport(Long shiftReportId) throws Exception {
        return refundRepository.findByShiftReportId(shiftReportId)
                .stream().map(RefundMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<RefundDto> getRefundByCashierAndDateRange(Long cashierId, LocalDateTime startDate, LocalDateTime endDate) throws Exception {
        return refundRepository.findByCashierIdAndCreatedAtBetween(cashierId,
                startDate,endDate).stream()
                .map(RefundMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<RefundDto> getRefundByBranch(Long branchId) throws Exception {
        return refundRepository.findByBranchId(branchId).stream()
                .map(RefundMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public RefundDto getRefundById(Long refundId) throws Exception {
        return refundRepository.findById(refundId)
                .map(RefundMapper::toDTO).orElseThrow(
                        ()-> new Exception("refund not found")
                );
    }

    @Override
    public void deleteRefund(Long refundId) throws Exception {
        Refund refund = refundRepository.findById(refundId).orElseThrow(
                ()-> new Exception("refund not found")
        );
        refundRepository.delete(refund);
    }
}
