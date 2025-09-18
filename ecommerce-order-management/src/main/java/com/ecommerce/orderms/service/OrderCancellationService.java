package com.ecommerce.orderms.service;

import com.ecommerce.orderms.entity.*;
import com.ecommerce.orderms.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service class implementing the cancel_order PL/SQL procedure logic in pure Java.
 * 
 * Original PL/SQL procedure: pkg_order_mgmt.cancel_order(p_order_id NUMBER, p_reason VARCHAR2)
 * 
 * This service handles:
 * 1. Refunding successful payments
 * 2. Unreserving and restocking inventory
 * 3. Updating order status to CANCELLED
 * 4. Audit logging for all operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderCancellationService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final OrderItemRepository orderItemRepository;
    private final InventoryRepository inventoryRepository;
    private final AuditLogRepository auditLogRepository;

    /**
     * Cancels an order by refunding payments, restoring inventory, and updating status.
     * 
     * @param orderId The ID of the order to cancel
     * @param reason The reason for cancellation
     * @return CancellationResult containing details of the cancellation
     * @throws OrderNotFoundException if the order doesn't exist
     * @throws OrderCancellationException if cancellation fails
     */
    @Transactional
    public CancellationResult cancelOrder(Long orderId, String reason) {
        log.info("Starting order cancellation for order ID: {}, reason: {}", orderId, reason);
        
        try {
            // Verify order exists
            Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));
            
            // Check if order can be cancelled
            if (order.getStatus() == Order.OrderStatus.CANCELLED) {
                throw new OrderCancellationException("Order is already cancelled: " + orderId);
            }
            
            CancellationResult result = new CancellationResult();
            result.setOrderId(orderId);
            result.setReason(reason);
            result.setCancellationTime(LocalDateTime.now());
            
            // Step 1: Process payment refunds
            BigDecimal totalRefunded = processPaymentRefunds(orderId, result);
            result.setTotalRefunded(totalRefunded);
            
            // Step 2: Unreserve and restock inventory
            int inventoryItemsProcessed = restoreInventory(orderId, result);
            result.setInventoryItemsProcessed(inventoryItemsProcessed);
            
            // Step 3: Update order status
            order.setStatus(Order.OrderStatus.CANCELLED);
            orderRepository.save(order);
            
            // Step 4: Log successful cancellation
            String auditDetails = String.format("Order %d cancelled: %s refund: %s", 
                orderId, reason, totalRefunded);
            logAudit("OrderCancellationService", "CANCEL_ORDER", auditDetails);
            
            result.setSuccess(true);
            log.info("Order cancellation completed successfully for order ID: {}", orderId);
            
            return result;
            
        } catch (Exception e) {
            // Log error and re-throw
            String errorDetails = String.format("Order cancellation failed for order %d: %s", 
                orderId, e.getMessage());
            logAudit("OrderCancellationService", "ERROR_CANCEL_ORDER", errorDetails);
            log.error("Order cancellation failed for order ID: {}", orderId, e);
            throw new OrderCancellationException("Failed to cancel order: " + orderId, e);
        }
    }

    /**
     * Processes payment refunds for successful payments.
     * Equivalent to the PL/SQL loop that processes payments with status 'SUCCESS'.
     */
    private BigDecimal processPaymentRefunds(Long orderId, CancellationResult result) {
        log.debug("Processing payment refunds for order ID: {}", orderId);
        
        // Find all successful payments for the order
        List<Payment> successfulPayments = paymentRepository.findByOrderIdAndStatus(
            orderId, Payment.PaymentStatus.SUCCESS);
        
        BigDecimal totalRefunded = BigDecimal.ZERO;
        int refundedPayments = 0;
        
        for (Payment payment : successfulPayments) {
            try {
                // Update payment status to REFUNDED
                payment.setStatus(Payment.PaymentStatus.REFUNDED);
                paymentRepository.save(payment);
                
                totalRefunded = totalRefunded.add(payment.getAmount());
                refundedPayments++;
                
                // Simulate external refund gateway call (as in original PL/SQL)
                String refundDetails = String.format("Refunded payment %d amount %s", 
                    payment.getPaymentId(), payment.getAmount());
                logAudit("OrderCancellationService", "REFUND", refundDetails);
                
                log.debug("Refunded payment ID: {}, amount: {}", 
                    payment.getPaymentId(), payment.getAmount());
                
            } catch (Exception e) {
                // Continue processing other payments even if one fails (like PL/SQL EXCEPTION WHEN OTHERS)
                log.warn("Failed to refund payment ID: {}, continuing with other payments", 
                    payment.getPaymentId(), e);
            }
        }
        
        result.setRefundedPayments(refundedPayments);
        log.debug("Processed {} payment refunds, total refunded: {}", refundedPayments, totalRefunded);
        
        return totalRefunded;
    }

    /**
     * Restores inventory by unreserving quantities and adding them back to available stock.
     * Equivalent to the PL/SQL cursor loop that processes order items.
     */
    private int restoreInventory(Long orderId, CancellationResult result) {
        log.debug("Restoring inventory for order ID: {}", orderId);
        
        // Get all order items for the order (equivalent to cursor c_items)
        List<OrderItem> orderItems = orderItemRepository.findByOrderOrderId(orderId);
        
        int itemsProcessed = 0;
        
        for (OrderItem orderItem : orderItems) {
            try {
                Long productId = orderItem.getProduct().getProductId();
                Long warehouseId = orderItem.getWarehouse().getWarehouseId();
                Long quantity = orderItem.getQuantity();
                
                // Find the inventory record
                Inventory inventory = inventoryRepository
                    .findByWarehouseWarehouseIdAndProductProductId(warehouseId, productId)
                    .orElse(null);
                
                if (inventory != null) {
                    // Unreserve quantity (equivalent to GREATEST(0, reserved_qty - quantity))
                    long newReservedQty = Math.max(0, inventory.getReservedQty() - quantity);
                    inventory.setReservedQty(newReservedQty);
                    
                    // Add quantity back to available stock
                    inventory.setQuantityOnHand(inventory.getQuantityOnHand() + quantity);
                    
                    // Update timestamp (equivalent to last_updated = SYSDATE)
                    inventory.setLastUpdated(LocalDateTime.now());
                    
                    inventoryRepository.save(inventory);
                    itemsProcessed++;
                    
                    log.debug("Restored inventory - Product: {}, Warehouse: {}, Quantity: {}", 
                        productId, warehouseId, quantity);
                } else {
                    log.warn("Inventory record not found for Product: {}, Warehouse: {}", 
                        productId, warehouseId);
                }
                
            } catch (Exception e) {
                log.error("Failed to restore inventory for order item ID: {}", 
                    orderItem.getOrderItemId(), e);
                // Continue processing other items
            }
        }
        
        log.debug("Processed {} inventory items for restoration", itemsProcessed);
        return itemsProcessed;
    }

    /**
     * Logs audit information (equivalent to log_audit procedure).
     * Uses autonomous transaction concept by saving immediately.
     */
    private void logAudit(String component, String action, String details) {
        try {
            AuditLog auditLog = AuditLog.builder()
                .component(component)
                .action(action)
                .details(details)
                .eventTime(LocalDateTime.now())
                .build();
            
            auditLogRepository.save(auditLog);
            
        } catch (Exception e) {
            // Swallow audit logging errors to avoid affecting main transaction
            // (equivalent to PL/SQL EXCEPTION WHEN OTHERS THEN NULL)
            log.warn("Failed to log audit entry: component={}, action={}", component, action, e);
        }
    }

    /**
     * Result object containing details of the cancellation operation.
     */
    public static class CancellationResult {
        private Long orderId;
        private String reason;
        private LocalDateTime cancellationTime;
        private BigDecimal totalRefunded = BigDecimal.ZERO;
        private int refundedPayments = 0;
        private int inventoryItemsProcessed = 0;
        private boolean success = false;

        // Getters and setters
        public Long getOrderId() { return orderId; }
        public void setOrderId(Long orderId) { this.orderId = orderId; }

        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }

        public LocalDateTime getCancellationTime() { return cancellationTime; }
        public void setCancellationTime(LocalDateTime cancellationTime) { this.cancellationTime = cancellationTime; }

        public BigDecimal getTotalRefunded() { return totalRefunded; }
        public void setTotalRefunded(BigDecimal totalRefunded) { this.totalRefunded = totalRefunded; }

        public int getRefundedPayments() { return refundedPayments; }
        public void setRefundedPayments(int refundedPayments) { this.refundedPayments = refundedPayments; }

        public int getInventoryItemsProcessed() { return inventoryItemsProcessed; }
        public void setInventoryItemsProcessed(int inventoryItemsProcessed) { this.inventoryItemsProcessed = inventoryItemsProcessed; }

        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }

        @Override
        public String toString() {
            return String.format("CancellationResult{orderId=%d, reason='%s', totalRefunded=%s, refundedPayments=%d, inventoryItemsProcessed=%d, success=%s}",
                orderId, reason, totalRefunded, refundedPayments, inventoryItemsProcessed, success);
        }
    }

    /**
     * Exception thrown when an order is not found.
     */
    public static class OrderNotFoundException extends RuntimeException {
        public OrderNotFoundException(String message) {
            super(message);
        }
    }

    /**
     * Exception thrown when order cancellation fails.
     */
    public static class OrderCancellationException extends RuntimeException {
        public OrderCancellationException(String message) {
            super(message);
        }
        
        public OrderCancellationException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}