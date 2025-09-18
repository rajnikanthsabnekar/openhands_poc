package com.ecommerce.orderms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "ORDERS", indexes = {
    @Index(name = "IDX_ORDERS_CUST", columnList = "CUSTOMER_ID")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Order {

    @Id
    @Column(name = "ORDER_ID")
    @SequenceGenerator(name = "seq_order_id", sequenceName = "SEQ_ORDER_ID", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_order_id")
    @EqualsAndHashCode.Include
    private Long orderId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CUSTOMER_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_ORDER_CUSTOMER"))
    @ToString.Exclude
    private Customer customer;

    @CreationTimestamp
    @Column(name = "ORDER_DATE")
    private LocalDateTime orderDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", length = 30)
    @Builder.Default
    private OrderStatus status = OrderStatus.NEW;

    @DecimalMin(value = "0.0", inclusive = true)
    @Column(name = "TOTAL_AMOUNT", precision = 14, scale = 2)
    @Builder.Default
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Size(max = 10)
    @Column(name = "CURRENCY", length = 10)
    @Builder.Default
    private String currency = "USD";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SHIPPING_ADDRESS_ID", foreignKey = @ForeignKey(name = "FK_ORDER_SHIP_ADDR"))
    @ToString.Exclude
    private Address shippingAddress;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "BILLING_ADDRESS_ID", foreignKey = @ForeignKey(name = "FK_ORDER_BILL_ADDR"))
    @ToString.Exclude
    private Address billingAddress;

    // Relationships
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @ToString.Exclude
    private List<OrderItem> orderItems;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @ToString.Exclude
    private List<Payment> payments;

    public enum OrderStatus {
        NEW, PROCESSING, SHIPPED, COMPLETED, CANCELLED, ON_HOLD
    }
}