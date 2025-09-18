package com.ecommerce.orderms.service;

import com.ecommerce.orderms.entity.*;
import com.ecommerce.orderms.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Test class for OrderCancellationService demonstrating the Java implementation
 * of the PL/SQL cancel_order procedure.
 */
@ExtendWith(MockitoExtension.class)
class OrderCancellationServiceTest {

    @Mock
    private OrderRepository orderRepository;
    
    @Mock
    private PaymentRepository paymentRepository;
    
    @Mock
    private OrderItemRepository orderItemRepository;
    
    @Mock
    private InventoryRepository inventoryRepository;
    
    @Mock
    private AuditLogRepository auditLogRepository;

    @InjectMocks
    private OrderCancellationService orderCancellationService;

    private Order testOrder;
    private Customer testCustomer;
    private Product testProduct;
    private Warehouse testWarehouse;

    @BeforeEach
    void setUp() {
        // Set up test data
        testCustomer = Customer.builder()
            .customerId(1L)
            .firstName("John")
            .lastName("Doe")
            .email("john.doe@example.com")
            .build();

        testOrder = Order.builder()
            .orderId(12345L)
            .customer(testCustomer)
            .status(Order.OrderStatus.PROCESSING)
            .totalAmount(new BigDecimal("299.99"))
            .build();

        testProduct = Product.builder()
            .productId(100L)
            .sku("PROD-001")
            .name("Test Product")
            .unitPrice(new BigDecimal("99.99"))
            .build();

        testWarehouse = Warehouse.builder()
            .warehouseId(1L)
            .name("Main Warehouse")
            .build();
    }

    @Test
    void testSuccessfulOrderCancellation() {
        // Given
        Long orderId = 12345L;
        String reason = "Customer requested cancellation";

        // Mock order exists
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(testOrder));

        // Mock successful payments
        Payment payment1 = createPayment(1L, new BigDecimal("150.00"), Payment.PaymentStatus.SUCCESS);
        Payment payment2 = createPayment(2L, new BigDecimal("149.99"), Payment.PaymentStatus.SUCCESS);
        List<Payment> successfulPayments = Arrays.asList(payment1, payment2);
        when(paymentRepository.findByOrderIdAndStatus(orderId, Payment.PaymentStatus.SUCCESS))
            .thenReturn(successfulPayments);

        // Mock order items
        OrderItem orderItem1 = createOrderItem(1L, testProduct, testWarehouse, 2L);
        OrderItem orderItem2 = createOrderItem(2L, testProduct, testWarehouse, 1L);
        List<OrderItem> orderItems = Arrays.asList(orderItem1, orderItem2);
        when(orderItemRepository.findByOrderOrderId(orderId)).thenReturn(orderItems);

        // Mock inventory
        Inventory inventory = createInventory(testProduct, testWarehouse, 50L, 10L);
        when(inventoryRepository.findByWarehouseWarehouseIdAndProductProductId(
            testWarehouse.getWarehouseId(), testProduct.getProductId()))
            .thenReturn(Optional.of(inventory));

        // When
        OrderCancellationService.CancellationResult result = 
            orderCancellationService.cancelOrder(orderId, reason);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getOrderId()).isEqualTo(orderId);
        assertThat(result.getReason()).isEqualTo(reason);
        assertThat(result.getTotalRefunded()).isEqualTo(new BigDecimal("299.99"));
        assertThat(result.getRefundedPayments()).isEqualTo(2);
        assertThat(result.getInventoryItemsProcessed()).isEqualTo(2);

        // Verify order status updated
        verify(orderRepository).save(argThat(order -> 
            order.getStatus() == Order.OrderStatus.CANCELLED));

        // Verify payments refunded
        verify(paymentRepository, times(2)).save(argThat(payment -> 
            payment.getStatus() == Payment.PaymentStatus.REFUNDED));

        // Verify inventory restored
        verify(inventoryRepository, times(2)).save(argThat(inv -> 
            inv.getQuantityOnHand() >= 50L && inv.getReservedQty() <= 10L));

        // Verify audit logging
        verify(auditLogRepository, atLeast(3)).save(any(AuditLog.class));
    }

    @Test
    void testOrderNotFound() {
        // Given
        Long orderId = 99999L;
        String reason = "Test cancellation";

        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> orderCancellationService.cancelOrder(orderId, reason))
            .isInstanceOf(OrderCancellationService.OrderNotFoundException.class)
            .hasMessageContaining("Order not found: " + orderId);

        // Verify no other operations were performed
        verify(paymentRepository, never()).findByOrderIdAndStatus(any(), any());
        verify(orderItemRepository, never()).findByOrderOrderId(any());
    }

    @Test
    void testOrderAlreadyCancelled() {
        // Given
        Long orderId = 12345L;
        String reason = "Test cancellation";
        
        testOrder.setStatus(Order.OrderStatus.CANCELLED);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(testOrder));

        // When & Then
        assertThatThrownBy(() -> orderCancellationService.cancelOrder(orderId, reason))
            .isInstanceOf(OrderCancellationService.OrderCancellationException.class)
            .hasMessageContaining("Order is already cancelled");
    }

    @Test
    void testPartialRefundFailure() {
        // Given
        Long orderId = 12345L;
        String reason = "Customer requested cancellation";

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(testOrder));

        // Mock one successful payment and one that will fail during refund
        Payment successfulPayment = createPayment(1L, new BigDecimal("150.00"), Payment.PaymentStatus.SUCCESS);
        Payment failingPayment = createPayment(2L, new BigDecimal("149.99"), Payment.PaymentStatus.SUCCESS);
        List<Payment> payments = Arrays.asList(successfulPayment, failingPayment);
        when(paymentRepository.findByOrderIdAndStatus(orderId, Payment.PaymentStatus.SUCCESS))
            .thenReturn(payments);

        // Mock save to fail for the second payment
        when(paymentRepository.save(successfulPayment)).thenReturn(successfulPayment);
        when(paymentRepository.save(failingPayment)).thenThrow(new RuntimeException("Payment gateway error"));

        // Mock empty order items to simplify test
        when(orderItemRepository.findByOrderOrderId(orderId)).thenReturn(Arrays.asList());

        // When
        OrderCancellationService.CancellationResult result = 
            orderCancellationService.cancelOrder(orderId, reason);

        // Then - should still succeed with partial refund
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getTotalRefunded()).isEqualTo(new BigDecimal("150.00")); // Only first payment refunded
        assertThat(result.getRefundedPayments()).isEqualTo(1);
    }

    @Test
    void testInventoryRestorationWithMissingInventoryRecord() {
        // Given
        Long orderId = 12345L;
        String reason = "Test cancellation";

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(testOrder));
        when(paymentRepository.findByOrderIdAndStatus(orderId, Payment.PaymentStatus.SUCCESS))
            .thenReturn(Arrays.asList());

        // Mock order item but no corresponding inventory record
        OrderItem orderItem = createOrderItem(1L, testProduct, testWarehouse, 2L);
        when(orderItemRepository.findByOrderOrderId(orderId)).thenReturn(Arrays.asList(orderItem));
        when(inventoryRepository.findByWarehouseWarehouseIdAndProductProductId(
            testWarehouse.getWarehouseId(), testProduct.getProductId()))
            .thenReturn(Optional.empty());

        // When
        OrderCancellationService.CancellationResult result = 
            orderCancellationService.cancelOrder(orderId, reason);

        // Then - should still succeed but with 0 inventory items processed
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getInventoryItemsProcessed()).isEqualTo(0);
    }

    @Test
    void testReservedQuantityCalculation() {
        // Given
        Long orderId = 12345L;
        String reason = "Test cancellation";

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(testOrder));
        when(paymentRepository.findByOrderIdAndStatus(orderId, Payment.PaymentStatus.SUCCESS))
            .thenReturn(Arrays.asList());

        // Mock order item with quantity 15
        OrderItem orderItem = createOrderItem(1L, testProduct, testWarehouse, 15L);
        when(orderItemRepository.findByOrderOrderId(orderId)).thenReturn(Arrays.asList(orderItem));

        // Mock inventory with reserved quantity 10 (less than order quantity)
        Inventory inventory = createInventory(testProduct, testWarehouse, 100L, 10L);
        when(inventoryRepository.findByWarehouseWarehouseIdAndProductProductId(
            testWarehouse.getWarehouseId(), testProduct.getProductId()))
            .thenReturn(Optional.of(inventory));

        // When
        orderCancellationService.cancelOrder(orderId, reason);

        // Then - verify reserved quantity is set to 0 (GREATEST(0, 10-15) = 0)
        verify(inventoryRepository).save(argThat(inv -> 
            inv.getReservedQty() == 0L && inv.getQuantityOnHand() == 115L));
    }

    // Helper methods to create test objects
    private Payment createPayment(Long paymentId, BigDecimal amount, Payment.PaymentStatus status) {
        return Payment.builder()
            .paymentId(paymentId)
            .order(testOrder)
            .amount(amount)
            .status(status)
            .method("CREDIT_CARD")
            .build();
    }

    private OrderItem createOrderItem(Long orderItemId, Product product, Warehouse warehouse, Long quantity) {
        return OrderItem.builder()
            .orderItemId(orderItemId)
            .order(testOrder)
            .product(product)
            .warehouse(warehouse)
            .quantity(quantity)
            .unitPrice(product.getUnitPrice())
            .build();
    }

    private Inventory createInventory(Product product, Warehouse warehouse, Long quantityOnHand, Long reservedQty) {
        return Inventory.builder()
            .inventoryId(1L)
            .product(product)
            .warehouse(warehouse)
            .quantityOnHand(quantityOnHand)
            .reservedQty(reservedQty)
            .lastUpdated(LocalDateTime.now())
            .build();
    }
}