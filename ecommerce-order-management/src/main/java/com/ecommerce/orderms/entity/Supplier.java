package com.ecommerce.orderms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "SUPPLIERS")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Supplier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "SUPPLIER_ID")
    @EqualsAndHashCode.Include
    private Long supplierId;

    @NotBlank
    @Size(max = 200)
    @Column(name = "NAME", nullable = false, length = 200)
    private String name;

    @Size(max = 200)
    @Column(name = "CONTACT_NAME", length = 200)
    private String contactName;

    @Size(max = 200)
    @Column(name = "CONTACT_EMAIL", length = 200)
    private String contactEmail;

    @Size(max = 20)
    @Column(name = "PHONE", length = 20)
    private String phone;

    // Relationships
    @OneToMany(mappedBy = "supplier", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @ToString.Exclude
    private List<Product> products;
}