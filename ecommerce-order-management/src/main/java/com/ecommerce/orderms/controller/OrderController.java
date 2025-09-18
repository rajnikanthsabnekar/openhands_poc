package com.ecommerce.orderms.controller;

import com.ecommerce.orderms.service.OrderCancellationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * REST Controller for order management operations.
 * Demonstrates the usage of the OrderCancellationService which implements
 * the PL/SQL cancel_order procedure logic in pure Java.
 */
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Order Management", description = "APIs for managing orders including cancellation")
public class OrderController {

    private final OrderCancellationService orderCancellationService;

    /**
     * Cancels an order using the Java implementation of the PL/SQL cancel_order procedure.
     * 
     * This endpoint demonstrates the complete order cancellation process:
     * 1. Refunds all successful payments
     * 2. Restores inventory by unreserving quantities
     * 3. Updates order status to CANCELLED
     * 4. Logs all operations for audit purposes
     * 
     * @param orderId The ID of the order to cancel
     * @param request The cancellation request containing the reason
     * @return CancellationResponse with details of the cancellation
     */
    @PostMapping("/{orderId}/cancel")
    @Operation(
        summary = "Cancel an order",
        description = "Cancels an order by refunding payments, restoring inventory, and updating status. " +
                     "This implements the PL/SQL pkg_order_mgmt.cancel_order procedure in pure Java."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Order cancelled successfully"),
        @ApiResponse(responseCode = "404", description = "Order not found"),
        @ApiResponse(responseCode = "400", description = "Invalid request or order cannot be cancelled"),
        @ApiResponse(responseCode = "500", description = "Internal server error during cancellation")
    })
    public ResponseEntity<CancellationResponse> cancelOrder(
            @Parameter(description = "Order ID to cancel", required = true)
            @PathVariable Long orderId,
            @Valid @RequestBody CancellationRequest request) {
        
        log.info("Received order cancellation request for order ID: {}", orderId);
        
        try {
            OrderCancellationService.CancellationResult result = 
                orderCancellationService.cancelOrder(orderId, request.getReason());
            
            CancellationResponse response = CancellationResponse.builder()
                .orderId(result.getOrderId())
                .reason(result.getReason())
                .cancellationTime(result.getCancellationTime())
                .totalRefunded(result.getTotalRefunded())
                .refundedPayments(result.getRefundedPayments())
                .inventoryItemsProcessed(result.getInventoryItemsProcessed())
                .success(result.isSuccess())
                .message("Order cancelled successfully")
                .build();
            
            log.info("Order cancellation completed: {}", response);
            return ResponseEntity.ok(response);
            
        } catch (OrderCancellationService.OrderNotFoundException e) {
            log.warn("Order not found for cancellation: {}", orderId);
            return ResponseEntity.notFound().build();
            
        } catch (OrderCancellationService.OrderCancellationException e) {
            log.error("Order cancellation failed: {}", e.getMessage());
            CancellationResponse errorResponse = CancellationResponse.builder()
                .orderId(orderId)
                .reason(request.getReason())
                .success(false)
                .message("Order cancellation failed: " + e.getMessage())
                .build();
            return ResponseEntity.badRequest().body(errorResponse);
            
        } catch (Exception e) {
            log.error("Unexpected error during order cancellation", e);
            CancellationResponse errorResponse = CancellationResponse.builder()
                .orderId(orderId)
                .reason(request.getReason())
                .success(false)
                .message("Internal server error during cancellation")
                .build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Request object for order cancellation.
     */
    public static class CancellationRequest {
        @NotBlank(message = "Cancellation reason is required")
        @Size(max = 500, message = "Reason cannot exceed 500 characters")
        private String reason;

        public CancellationRequest() {}

        public CancellationRequest(String reason) {
            this.reason = reason;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }
    }

    /**
     * Response object for order cancellation.
     */
    public static class CancellationResponse {
        private Long orderId;
        private String reason;
        private java.time.LocalDateTime cancellationTime;
        private java.math.BigDecimal totalRefunded;
        private int refundedPayments;
        private int inventoryItemsProcessed;
        private boolean success;
        private String message;

        public static CancellationResponseBuilder builder() {
            return new CancellationResponseBuilder();
        }

        // Getters and setters
        public Long getOrderId() { return orderId; }
        public void setOrderId(Long orderId) { this.orderId = orderId; }

        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }

        public java.time.LocalDateTime getCancellationTime() { return cancellationTime; }
        public void setCancellationTime(java.time.LocalDateTime cancellationTime) { this.cancellationTime = cancellationTime; }

        public java.math.BigDecimal getTotalRefunded() { return totalRefunded; }
        public void setTotalRefunded(java.math.BigDecimal totalRefunded) { this.totalRefunded = totalRefunded; }

        public int getRefundedPayments() { return refundedPayments; }
        public void setRefundedPayments(int refundedPayments) { this.refundedPayments = refundedPayments; }

        public int getInventoryItemsProcessed() { return inventoryItemsProcessed; }
        public void setInventoryItemsProcessed(int inventoryItemsProcessed) { this.inventoryItemsProcessed = inventoryItemsProcessed; }

        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }

        @Override
        public String toString() {
            return String.format("CancellationResponse{orderId=%d, success=%s, totalRefunded=%s, refundedPayments=%d, inventoryItemsProcessed=%d, message='%s'}",
                orderId, success, totalRefunded, refundedPayments, inventoryItemsProcessed, message);
        }

        public static class CancellationResponseBuilder {
            private Long orderId;
            private String reason;
            private java.time.LocalDateTime cancellationTime;
            private java.math.BigDecimal totalRefunded;
            private int refundedPayments;
            private int inventoryItemsProcessed;
            private boolean success;
            private String message;

            public CancellationResponseBuilder orderId(Long orderId) {
                this.orderId = orderId;
                return this;
            }

            public CancellationResponseBuilder reason(String reason) {
                this.reason = reason;
                return this;
            }

            public CancellationResponseBuilder cancellationTime(java.time.LocalDateTime cancellationTime) {
                this.cancellationTime = cancellationTime;
                return this;
            }

            public CancellationResponseBuilder totalRefunded(java.math.BigDecimal totalRefunded) {
                this.totalRefunded = totalRefunded;
                return this;
            }

            public CancellationResponseBuilder refundedPayments(int refundedPayments) {
                this.refundedPayments = refundedPayments;
                return this;
            }

            public CancellationResponseBuilder inventoryItemsProcessed(int inventoryItemsProcessed) {
                this.inventoryItemsProcessed = inventoryItemsProcessed;
                return this;
            }

            public CancellationResponseBuilder success(boolean success) {
                this.success = success;
                return this;
            }

            public CancellationResponseBuilder message(String message) {
                this.message = message;
                return this;
            }

            public CancellationResponse build() {
                CancellationResponse response = new CancellationResponse();
                response.setOrderId(this.orderId);
                response.setReason(this.reason);
                response.setCancellationTime(this.cancellationTime);
                response.setTotalRefunded(this.totalRefunded);
                response.setRefundedPayments(this.refundedPayments);
                response.setInventoryItemsProcessed(this.inventoryItemsProcessed);
                response.setSuccess(this.success);
                response.setMessage(this.message);
                return response;
            }
        }
    }
}