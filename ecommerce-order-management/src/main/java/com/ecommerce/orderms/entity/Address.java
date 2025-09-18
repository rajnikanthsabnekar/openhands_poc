package com.ecommerce.orderms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "ADDRESSES")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ADDRESS_ID")
    @EqualsAndHashCode.Include
    private Long addressId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CUSTOMER_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_ADDR_CUST"))
    @ToString.Exclude
    private Customer customer;

    @NotBlank
    @Size(max = 200)
    @Column(name = "ADDRESS_LINE1", nullable = false, length = 200)
    private String addressLine1;

    @Size(max = 200)
    @Column(name = "ADDRESS_LINE2", length = 200)
    private String addressLine2;

    @NotBlank
    @Size(max = 100)
    @Column(name = "CITY", nullable = false, length = 100)
    private String city;

    @Size(max = 100)
    @Column(name = "STATE", length = 100)
    private String state;

    @Size(max = 20)
    @Column(name = "POSTAL_CODE", length = 20)
    private String postalCode;

    @Size(max = 100)
    @Column(name = "COUNTRY", length = 100)
    @Builder.Default
    private String country = "USA";

    @Column(name = "IS_DEFAULT", length = 1)
    @Builder.Default
    private Boolean isDefault = false;

    // Relationships
    @OneToMany(mappedBy = "shippingAddress", fetch = FetchType.LAZY)
    @ToString.Exclude
    private List<Order> shippingOrders;

    @OneToMany(mappedBy = "billingAddress", fetch = FetchType.LAZY)
    @ToString.Exclude
    private List<Order> billingOrders;
}