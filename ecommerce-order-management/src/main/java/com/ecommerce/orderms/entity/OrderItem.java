package com.ecommerce.orderms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import lombok.*;
import org.hibernate.annotations.Formula;

import java.math.BigDecimal;

@Entity
@Table(name = "ORDER_ITEMS", indexes = {
    @Index(name = "IDX_ORDER_ITEMS_ORDER", columnList = "ORDER_ID")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ORDER_ITEM_ID")
    @EqualsAndHashCode.Include
    private Long orderItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ORDER_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_ITEM_ORDER"))
    @ToString.Exclude
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PRODUCT_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_ITEM_PROD"))
    @ToString.Exclude
    private Product product;

    @DecimalMin(value = "0.0", inclusive = true)
    @Column(name = "UNIT_PRICE", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Min(1)
    @Column(name = "QUANTITY", nullable = false)
    private Long quantity;

    // Virtual column - computed in database
    @Formula("UNIT_PRICE * QUANTITY")
    private BigDecimal lineTotal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "WAREHOUSE_ID", foreignKey = @ForeignKey(name = "FK_ITEM_WH"))
    @ToString.Exclude
    private Warehouse warehouse;

    // Helper method to calculate line total in Java
    public BigDecimal calculateLineTotal() {
        if (unitPrice != null && quantity != null) {
            return unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
        return BigDecimal.ZERO;
    }
}