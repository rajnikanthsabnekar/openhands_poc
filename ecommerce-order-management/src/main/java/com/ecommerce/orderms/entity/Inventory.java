package com.ecommerce.orderms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "INVENTORY", 
       uniqueConstraints = @UniqueConstraint(name = "UQ_INV_WAREHOUSE_PRODUCT", 
                                           columnNames = {"WAREHOUSE_ID", "PRODUCT_ID"}),
       indexes = {
           @Index(name = "IDX_INVENTORY_PROD", columnList = "PRODUCT_ID")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "INVENTORY_ID")
    @EqualsAndHashCode.Include
    private Long inventoryId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "WAREHOUSE_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_INV_WH"))
    @ToString.Exclude
    private Warehouse warehouse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PRODUCT_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_INV_PROD"))
    @ToString.Exclude
    private Product product;

    @Min(0)
    @Column(name = "QUANTITY_ON_HAND")
    @Builder.Default
    private Long quantityOnHand = 0L;

    @Min(0)
    @Column(name = "RESERVED_QTY")
    @Builder.Default
    private Long reservedQty = 0L;

    @UpdateTimestamp
    @Column(name = "LAST_UPDATED")
    private LocalDateTime lastUpdated;

    // Computed property for available quantity
    public Long getAvailableQuantity() {
        return quantityOnHand - reservedQty;
    }
}