package com.ecommerce.orderms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "CUSTOMERS")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Customer {

    @Id
    @Column(name = "CUSTOMER_ID")
    @SequenceGenerator(name = "seq_customer_id", sequenceName = "SEQ_CUSTOMER_ID", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_customer_id")
    @EqualsAndHashCode.Include
    private Long customerId;

    @NotBlank
    @Size(max = 100)
    @Column(name = "FIRST_NAME", nullable = false, length = 100)
    private String firstName;

    @NotBlank
    @Size(max = 100)
    @Column(name = "LAST_NAME", nullable = false, length = 100)
    private String lastName;

    @Email
    @NotBlank
    @Size(max = 200)
    @Column(name = "EMAIL", nullable = false, unique = true, length = 200)
    private String email;

    @Size(max = 20)
    @Column(name = "PHONE", length = 20)
    private String phone;

    @CreationTimestamp
    @Column(name = "REGISTERED_ON")
    private LocalDate registeredOn;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", length = 20)
    @Builder.Default
    private CustomerStatus status = CustomerStatus.ACTIVE;

    // Relationships
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @ToString.Exclude
    private List<Address> addresses;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @ToString.Exclude
    private List<Order> orders;

    public enum CustomerStatus {
        ACTIVE, SUSPENDED, CLOSED
    }
}