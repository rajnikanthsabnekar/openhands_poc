package com.ecommerce.orderms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableJpaRepositories
@EnableTransactionManagement
public class EcommerceOrderManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(EcommerceOrderManagementApplication.class, args);
    }
}