package com.pos.system.repository;

import com.pos.system.modal.Refund;
import com.pos.system.modal.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;


@Repository
public interface RefundRepository extends JpaRepository<Refund,Long> {

    List<Refund> findByCashierIdAndCreatedAtBetween(Long cashierId,
                                                  LocalDateTime from,
                                                  LocalDateTime to);

    List<Refund> findByCashierId(Long id);
    List<Refund> findByShiftReportId(Long id);
    List<Refund> findByBranchId(Long id);
    List<Refund> findByOrderId(Long orderId);

}
