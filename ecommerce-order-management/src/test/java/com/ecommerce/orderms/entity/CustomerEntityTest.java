package com.ecommerce.orderms.entity;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class CustomerEntityTest {

    @Test
    void testCustomerEntityCreation() {
        // Test Lombok @Builder functionality
        Customer customer = Customer.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("555-1234")
                .status(Customer.CustomerStatus.ACTIVE)
                .build();

        // Test Lombok @Data getters
        assertThat(customer.getFirstName()).isEqualTo("John");
        assertThat(customer.getLastName()).isEqualTo("Doe");
        assertThat(customer.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(customer.getPhone()).isEqualTo("555-1234");
        assertThat(customer.getStatus()).isEqualTo(Customer.CustomerStatus.ACTIVE);
    }

    @Test
    void testCustomerDefaultValues() {
        Customer customer = Customer.builder()
                .firstName("Jane")
                .lastName("Smith")
                .email("jane.smith@example.com")
                .build();

        // Test default status
        assertThat(customer.getStatus()).isEqualTo(Customer.CustomerStatus.ACTIVE);
    }

    @Test
    void testCustomerEqualsAndHashCode() {
        Customer customer1 = Customer.builder()
                .customerId(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .build();

        Customer customer2 = Customer.builder()
                .customerId(1L)
                .firstName("Jane")  // Different name
                .lastName("Smith")  // Different name
                .email("jane.smith@example.com")  // Different email
                .build();

        // Should be equal because only customerId is included in equals/hashCode
        assertThat(customer1).isEqualTo(customer2);
        assertThat(customer1.hashCode()).isEqualTo(customer2.hashCode());
    }

    @Test
    void testCustomerStatusEnum() {
        // Test all enum values
        assertThat(Customer.CustomerStatus.ACTIVE).isNotNull();
        assertThat(Customer.CustomerStatus.SUSPENDED).isNotNull();
        assertThat(Customer.CustomerStatus.CLOSED).isNotNull();
        
        // Test enum count
        assertThat(Customer.CustomerStatus.values()).hasSize(3);
    }
}