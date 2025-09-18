package com.ecommerce.orderms.repository;

import com.ecommerce.orderms.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByOrderOrderId(Long orderId);

    List<Payment> findByStatus(Payment.PaymentStatus status);

    List<Payment> findByMethod(String method);

    List<Payment> findByPaidOnBetween(LocalDateTime startDate, LocalDateTime endDate);

    @Query("SELECT p FROM Payment p WHERE p.order.orderId = :orderId AND p.status = :status")
    List<Payment> findByOrderIdAndStatus(@Param("orderId") Long orderId, 
                                        @Param("status") Payment.PaymentStatus status);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.order.orderId = :orderId AND p.status = 'SUCCESS'")
    BigDecimal getTotalPaidAmountByOrderId(@Param("orderId") Long orderId);

    @Query("SELECT p FROM Payment p WHERE p.amount >= :minAmount")
    List<Payment> findByMinimumAmount(@Param("minAmount") BigDecimal minAmount);

    @Query("SELECT COUNT(p) FROM Payment p WHERE p.status = :status")
    long countByStatus(@Param("status") Payment.PaymentStatus status);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.status = 'SUCCESS' AND p.paidOn BETWEEN :startDate AND :endDate")
    BigDecimal getTotalRevenueByDateRange(@Param("startDate") LocalDateTime startDate,
                                         @Param("endDate") LocalDateTime endDate);

    @Query("SELECT p.method, COUNT(p) FROM Payment p WHERE p.status = 'SUCCESS' GROUP BY p.method")
    List<Object[]> getPaymentMethodStatistics();

    List<Payment> findByTransactionRef(String transactionRef);

    @Query("SELECT p FROM Payment p WHERE p.order.customer.customerId = :customerId")
    List<Payment> findByCustomerId(@Param("customerId") Long customerId);
}