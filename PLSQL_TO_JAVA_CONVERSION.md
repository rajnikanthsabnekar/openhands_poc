# PL/SQL to Java Conversion: cancel_order Procedure

## Overview

This document demonstrates the conversion of the PL/SQL `cancel_order` procedure from the Oracle database schema into pure Java business logic using Spring Boot, JPA, and modern Java practices.

## Original PL/SQL Procedure

```sql
PROCEDURE cancel_order(p_order_id NUMBER, p_reason VARCHAR2) IS
  CURSOR c_items IS
    SELECT product_id, quantity, warehouse_id FROM order_items WHERE order_id = p_order_id FOR UPDATE;
  v_total_refunded NUMBER := 0;
BEGIN
  -- mark payments refunded where applicable
  FOR r IN (SELECT payment_id, amount FROM payments WHERE order_id = p_order_id AND status = 'SUCCESS') LOOP
    BEGIN
      UPDATE payments SET status = 'REFUNDED' WHERE payment_id = r.payment_id;
      v_total_refunded := v_total_refunded + r.amount;
      -- call external refund gateway (simulated with log)
      log_audit('pkg_order_mgmt', 'REFUND', 'Refunded payment '||r.payment_id||' amount '||r.amount);
    EXCEPTION WHEN OTHERS THEN
      NULL;
    END;
  END LOOP;

  -- unreserve inventory and restock
  FOR rec IN c_items LOOP
    UPDATE inventory
    SET reserved_qty = GREATEST(0, reserved_qty - rec.quantity),
        quantity_on_hand = quantity_on_hand + rec.quantity,
        last_updated = SYSDATE
    WHERE product_id = rec.product_id AND warehouse_id = rec.warehouse_id;
  END LOOP;

  -- update order status
  UPDATE orders SET status = 'CANCELLED' WHERE order_id = p_order_id;

  log_audit('pkg_order_mgmt', 'CANCEL_ORDER', 'Order '||p_order_id||' cancelled: '||p_reason||' refund:'||v_total_refunded);
EXCEPTION WHEN OTHERS THEN
  log_audit('pkg_order_mgmt', 'ERROR_CANCEL_ORDER', DBMS_LOB.SUBSTR(SQLERRM,4000,1));
  RAISE;
END cancel_order;
```

## Java Implementation

### Service Class: OrderCancellationService

The Java implementation is structured as a Spring service with the following key components:

```java
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OrderCancellationService {
    
    public CancellationResult cancelOrder(Long orderId, String reason) {
        // Implementation details...
    }
}
```

## Conversion Mapping

### 1. Database Operations

| PL/SQL Concept | Java Implementation |
|----------------|-------------------|
| `CURSOR c_items` | `List<OrderItem> orderItems = orderItemRepository.findByOrderOrderId(orderId)` |
| `FOR r IN (SELECT ...)` | `List<Payment> payments = paymentRepository.findByOrderIdAndStatus(...)` |
| `UPDATE payments SET...` | `payment.setStatus(...); paymentRepository.save(payment)` |
| `FOR UPDATE` | `@Transactional` annotation provides transaction isolation |

### 2. Error Handling

| PL/SQL | Java |
|--------|------|
| `EXCEPTION WHEN OTHERS THEN NULL` | `try-catch` blocks with logging, continue processing |
| `RAISE` | `throw new OrderCancellationException(...)` |
| Global exception handler | Service-level exception handling with custom exceptions |

### 3. Data Types and Variables

| PL/SQL | Java |
|--------|------|
| `NUMBER` | `Long`, `BigDecimal` |
| `VARCHAR2` | `String` |
| `SYSDATE` | `LocalDateTime.now()` |
| `v_total_refunded NUMBER := 0` | `BigDecimal totalRefunded = BigDecimal.ZERO` |

### 4. Business Logic Flow

| PL/SQL Step | Java Method |
|-------------|-------------|
| Payment refund loop | `processPaymentRefunds()` |
| Inventory restoration loop | `restoreInventory()` |
| Order status update | Direct JPA entity update |
| Audit logging | `logAudit()` method |

## Key Features of the Java Implementation

### 1. Type Safety and Validation
```java
// Strong typing with validation
@NotNull
private Long orderId;

@NotBlank(message = "Cancellation reason is required")
@Size(max = 500, message = "Reason cannot exceed 500 characters")
private String reason;
```

### 2. Transaction Management
```java
@Transactional  // Replaces PL/SQL transaction handling
public CancellationResult cancelOrder(Long orderId, String reason) {
    // All operations within single transaction
}
```

### 3. Error Handling with Custom Exceptions
```java
public static class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(String message) {
        super(message);
    }
}

public static class OrderCancellationException extends RuntimeException {
    public OrderCancellationException(String message, Throwable cause) {
        super(message, cause);
    }
}
```

### 4. Comprehensive Result Object
```java
public static class CancellationResult {
    private Long orderId;
    private String reason;
    private LocalDateTime cancellationTime;
    private BigDecimal totalRefunded;
    private int refundedPayments;
    private int inventoryItemsProcessed;
    private boolean success;
    // ... getters and setters
}
```

### 5. Repository Pattern for Data Access
```java
// Instead of direct SQL, use Spring Data JPA repositories
private final OrderRepository orderRepository;
private final PaymentRepository paymentRepository;
private final OrderItemRepository orderItemRepository;
private final InventoryRepository inventoryRepository;
private final AuditLogRepository auditLogRepository;
```

## Advantages of Java Implementation

### 1. **Type Safety**
- Compile-time type checking prevents runtime errors
- IDE support with auto-completion and refactoring
- Clear method signatures and return types

### 2. **Testability**
- Easy unit testing with mocking frameworks (Mockito)
- Dependency injection allows for test doubles
- Comprehensive test coverage possible

### 3. **Maintainability**
- Object-oriented design with clear separation of concerns
- Logging and monitoring integration
- Exception handling with meaningful error messages

### 4. **Performance**
- JPA optimizations (batch processing, lazy loading)
- Connection pooling
- Caching capabilities

### 5. **Integration**
- RESTful API endpoints
- JSON serialization/deserialization
- OpenAPI documentation generation

## REST API Usage

The service is exposed through a REST controller:

```bash
# Cancel an order
POST /api/v1/orders/12345/cancel
Content-Type: application/json

{
  "reason": "Customer requested cancellation due to delivery delay"
}
```

Response:
```json
{
  "orderId": 12345,
  "reason": "Customer requested cancellation due to delivery delay",
  "cancellationTime": "2024-01-15T10:30:00",
  "totalRefunded": 299.99,
  "refundedPayments": 2,
  "inventoryItemsProcessed": 3,
  "success": true,
  "message": "Order cancelled successfully"
}
```

## Testing Strategy

### Unit Tests
```java
@ExtendWith(MockitoExtension.class)
class OrderCancellationServiceTest {
    
    @Test
    void testSuccessfulOrderCancellation() {
        // Given - mock data setup
        // When - call service method
        // Then - verify results and interactions
    }
    
    @Test
    void testOrderNotFound() {
        // Test exception handling
    }
    
    @Test
    void testPartialRefundFailure() {
        // Test resilience to partial failures
    }
}
```

### Integration Tests
- Test with real database (H2 for testing)
- Verify transaction rollback scenarios
- Test concurrent access patterns

## Performance Considerations

### 1. **Batch Operations**
```java
// Process multiple items efficiently
List<Payment> paymentsToUpdate = // ... collect payments
paymentRepository.saveAll(paymentsToUpdate);  // Batch update
```

### 2. **Lazy Loading**
```java
@ManyToOne(fetch = FetchType.LAZY)
private Customer customer;  // Load only when needed
```

### 3. **Query Optimization**
```java
// Custom queries for specific use cases
@Query("SELECT p FROM Payment p WHERE p.order.orderId = :orderId AND p.status = :status")
List<Payment> findByOrderIdAndStatus(@Param("orderId") Long orderId, 
                                    @Param("status") PaymentStatus status);
```

## Deployment and Monitoring

### 1. **Application Properties**
```properties
# Database configuration
spring.datasource.url=jdbc:oracle:thin:@localhost:1521:xe
spring.jpa.hibernate.ddl-auto=validate

# Logging
logging.level.com.ecommerce.orderms.service=DEBUG
```

### 2. **Health Checks**
```java
@Component
public class OrderServiceHealthIndicator implements HealthIndicator {
    @Override
    public Health health() {
        // Check service health
    }
}
```

### 3. **Metrics**
```java
@Timed(name = "order.cancellation", description = "Time taken to cancel orders")
public CancellationResult cancelOrder(Long orderId, String reason) {
    // Implementation with metrics
}
```

## Migration Strategy

### 1. **Parallel Execution**
- Run both PL/SQL and Java implementations in parallel
- Compare results for validation
- Gradual migration of traffic

### 2. **Feature Flags**
```java
@ConditionalOnProperty(name = "order.cancellation.use-java", havingValue = "true")
@Service
public class OrderCancellationService {
    // Java implementation
}
```

### 3. **Rollback Plan**
- Keep PL/SQL procedures as backup
- Database-level feature toggles
- Monitoring and alerting for issues

## Conclusion

The Java implementation provides:
- **Better maintainability** through object-oriented design
- **Enhanced testability** with comprehensive unit and integration tests
- **Improved type safety** preventing runtime errors
- **Modern API integration** with REST endpoints and JSON
- **Better monitoring and observability** with structured logging and metrics

The conversion demonstrates how complex PL/SQL business logic can be successfully migrated to Java while maintaining functionality and improving code quality.