package com.ecommerce.orderms.repository;

import com.ecommerce.orderms.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {

    List<Address> findByCustomerCustomerId(Long customerId);

    Optional<Address> findByCustomerCustomerIdAndIsDefaultTrue(Long customerId);

    List<Address> findByCity(String city);

    List<Address> findByState(String state);

    List<Address> findByCountry(String country);

    @Query("SELECT a FROM Address a WHERE a.customer.customerId = :customerId AND a.isDefault = true")
    Optional<Address> findDefaultAddressByCustomerId(@Param("customerId") Long customerId);

    @Query("SELECT a FROM Address a WHERE a.city = :city AND a.state = :state")
    List<Address> findByCityAndState(@Param("city") String city, @Param("state") String state);
}