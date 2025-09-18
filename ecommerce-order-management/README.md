# E-Commerce Order Management System

A Spring Boot application with JPA entities and Lombok for managing e-commerce orders, built from the Oracle PL/SQL schema.

## Project Structure

```
ecommerce-order-management/
├── src/
│   ├── main/
│   │   ├── java/com/ecommerce/orderms/
│   │   │   ├── entity/           # JPA Entity classes
│   │   │   ├── repository/       # Spring Data JPA repositories
│   │   │   ├── service/          # Business logic services
│   │   │   ├── controller/       # REST controllers
│   │   │   ├── config/           # Configuration classes
│   │   │   └── EcommerceOrderManagementApplication.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── application-test.properties
│   └── test/
│       └── java/com/ecommerce/orderms/
├── pom.xml
└── README.md
```

## Database Schema

The application is based on an Oracle database schema with the following tables:

### Core Entities
1. **CUSTOMERS** - Customer information and registration details
2. **ADDRESSES** - Customer addresses (shipping/billing)
3. **CATEGORIES** - Hierarchical product categories
4. **SUPPLIERS** - Product suppliers
5. **PRODUCTS** - Product catalog
6. **WAREHOUSES** - Warehouse locations
7. **INVENTORY** - Stock management by warehouse and product
8. **ORDERS** - Customer orders
9. **ORDER_ITEMS** - Individual items within orders
10. **PAYMENTS** - Payment transactions
11. **AUDIT_LOG** - System audit logging

### Key Relationships
- Customer → Addresses (1:M)
- Customer → Orders (1:M)
- Category → Products (1:M)
- Category → Category (Self-referencing hierarchy)
- Supplier → Products (1:M)
- Warehouse ↔ Product (M:M via Inventory)
- Order → OrderItems (1:M)
- Order → Payments (1:M)

## Technologies Used

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **Lombok** - Reduces boilerplate code
- **Oracle Database** - Primary database
- **H2 Database** - Testing
- **Maven** - Build tool
- **SpringDoc OpenAPI** - API documentation

## Key Features

### JPA Entities with Lombok
- All entities use Lombok annotations (`@Data`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor`)
- Proper JPA relationships with lazy loading
- Validation annotations
- Enum types for status fields
- Computed properties and formulas

### Repository Layer
- Spring Data JPA repositories for all entities
- Custom query methods using `@Query`
- Named queries following Spring Data conventions
- Bulk operations and aggregation queries

### Configuration
- Oracle database configuration
- H2 for testing
- JPA/Hibernate settings optimized for Oracle
- Connection pooling with HikariCP

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- Oracle Database (or modify configuration for other databases)

### Database Setup
1. Create Oracle database schema using `relational_schema_plsql.sql`
2. Update database connection details in `application.properties`

### Running the Application
```bash
# Clone and navigate to project
cd ecommerce-order-management

# Build the project
mvn clean compile

# Run tests
mvn test

# Start the application
mvn spring-boot:run
```

### API Documentation
Once running, access Swagger UI at: `http://localhost:8080/swagger-ui.html`

## Configuration

### Database Configuration
Update `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:oracle:thin:@your-host:1521:your-sid
spring.datasource.username=your-username
spring.datasource.password=your-password
```

### JPA Settings
- `hibernate.ddl-auto=validate` - Validates schema against entities
- Batch processing enabled for better performance
- SQL logging enabled for development

## Entity Highlights

### Customer Entity
```java
@Entity
@Table(name = "CUSTOMERS")
@Data
@Builder
public class Customer {
    @Id
    @SequenceGenerator(name = "seq_customer_id", sequenceName = "SEQ_CUSTOMER_ID")
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_customer_id")
    private Long customerId;
    
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL)
    private List<Address> addresses;
    // ... other fields
}
```

### Order Entity with Enums
```java
@Entity
@Table(name = "ORDERS")
@Data
@Builder
public class Order {
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    
    public enum OrderStatus {
        NEW, PROCESSING, SHIPPED, COMPLETED, CANCELLED, ON_HOLD
    }
}
```

### Inventory with Computed Properties
```java
@Entity
@Table(name = "INVENTORY")
@Data
@Builder
public class Inventory {
    private Long quantityOnHand;
    private Long reservedQty;
    
    public Long getAvailableQuantity() {
        return quantityOnHand - reservedQty;
    }
}
```

## Repository Examples

### Custom Queries
```java
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByEmail(String email);
    
    @Query("SELECT c FROM Customer c WHERE c.registeredOn BETWEEN :start AND :end")
    List<Customer> findByRegistrationDateRange(@Param("start") LocalDate start, 
                                              @Param("end") LocalDate end);
}
```

### Aggregation Queries
```java
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status = :status")
    BigDecimal getTotalRevenueByStatus(@Param("status") Order.OrderStatus status);
}
```

## Testing

The project includes test configuration with H2 in-memory database:
- `application-test.properties` for test-specific settings
- H2 console available at `/h2-console` during tests
- Schema auto-creation for tests

## Next Steps

To extend this project, consider adding:
1. Service layer with business logic
2. REST controllers for API endpoints
3. DTO classes for API responses
4. Exception handling
5. Security configuration
6. Integration tests
7. Docker configuration
8. Caching with Redis
9. Message queues for order processing
10. Monitoring and metrics

## License

This project is created for demonstration purposes based on the Oracle PL/SQL schema analysis.