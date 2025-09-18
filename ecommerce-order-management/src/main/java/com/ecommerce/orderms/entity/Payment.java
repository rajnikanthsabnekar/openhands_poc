package com.ecommerce.orderms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "PAYMENTS", indexes = {
    @Index(name = "IDX_PAYMENTS_ORDER", columnList = "ORDER_ID")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PAYMENT_ID")
    @EqualsAndHashCode.Include
    private Long paymentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ORDER_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_PAY_ORDER"))
    @ToString.Exclude
    private Order order;

    @CreationTimestamp
    @Column(name = "PAID_ON")
    private LocalDateTime paidOn;

    @DecimalMin(value = "0.0", inclusive = true)
    @Column(name = "AMOUNT", nullable = false, precision = 14, scale = 2)
    private BigDecimal amount;

    @NotBlank
    @Size(max = 50)
    @Column(name = "METHOD", nullable = false, length = 50)
    private String method;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", length = 30)
    @Builder.Default
    private PaymentStatus status = PaymentStatus.PENDING;

    @Size(max = 200)
    @Column(name = "TRANSACTION_REF", length = 200)
    private String transactionRef;

    public enum PaymentStatus {
        PENDING, SUCCESS, FAILED, REFUNDED
    }
}