package com.ecommerce.orderms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "WAREHOUSES")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Warehouse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "WAREHOUSE_ID")
    @EqualsAndHashCode.Include
    private Long warehouseId;

    @NotBlank
    @Size(max = 200)
    @Column(name = "NAME", nullable = false, length = 200)
    private String name;

    @Size(max = 300)
    @Column(name = "LOCATION", length = 300)
    private String location;

    @Column(name = "CAPACITY")
    private Long capacity;

    // Relationships
    @OneToMany(mappedBy = "warehouse", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @ToString.Exclude
    private List<Inventory> inventories;

    @OneToMany(mappedBy = "warehouse", fetch = FetchType.LAZY)
    @ToString.Exclude
    private List<OrderItem> orderItems;
}