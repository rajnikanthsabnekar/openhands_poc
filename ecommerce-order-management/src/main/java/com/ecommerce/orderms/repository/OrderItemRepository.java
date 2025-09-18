package com.ecommerce.orderms.repository;

import com.ecommerce.orderms.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByOrderOrderId(Long orderId);

    List<OrderItem> findByProductProductId(Long productId);

    List<OrderItem> findByWarehouseWarehouseId(Long warehouseId);

    @Query("SELECT oi FROM OrderItem oi WHERE oi.order.orderId = :orderId AND oi.product.productId = :productId")
    List<OrderItem> findByOrderIdAndProductId(@Param("orderId") Long orderId, 
                                             @Param("productId") Long productId);

    @Query("SELECT SUM(oi.quantity) FROM OrderItem oi WHERE oi.product.productId = :productId")
    Long getTotalQuantitySoldByProductId(@Param("productId") Long productId);

    @Query("SELECT SUM(oi.unitPrice * oi.quantity) FROM OrderItem oi WHERE oi.order.orderId = :orderId")
    BigDecimal calculateOrderTotal(@Param("orderId") Long orderId);

    @Query("SELECT oi FROM OrderItem oi WHERE oi.unitPrice * oi.quantity >= :minLineTotal")
    List<OrderItem> findByMinimumLineTotal(@Param("minLineTotal") BigDecimal minLineTotal);

    @Query("SELECT COUNT(oi) FROM OrderItem oi WHERE oi.order.orderId = :orderId")
    long countItemsByOrderId(@Param("orderId") Long orderId);

    @Query("SELECT oi.product.productId, SUM(oi.quantity) FROM OrderItem oi GROUP BY oi.product.productId ORDER BY SUM(oi.quantity) DESC")
    List<Object[]> findTopSellingProducts();

    @Query("SELECT oi FROM OrderItem oi WHERE oi.order.customer.customerId = :customerId")
    List<OrderItem> findByCustomerId(@Param("customerId") Long customerId);
}