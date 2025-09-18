package com.ecommerce.orderms.repository;

import com.ecommerce.orderms.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    Optional<Supplier> findByName(String name);

    List<Supplier> findByNameContainingIgnoreCase(String name);

    Optional<Supplier> findByContactEmail(String contactEmail);

    List<Supplier> findByContactNameContainingIgnoreCase(String contactName);

    @Query("SELECT s FROM Supplier s WHERE s.phone = :phone")
    List<Supplier> findByPhone(@Param("phone") String phone);

    @Query("SELECT COUNT(p) FROM Product p WHERE p.supplier.supplierId = :supplierId")
    long countProductsBySupplierId(@Param("supplierId") Long supplierId);

    boolean existsByName(String name);

    boolean existsByContactEmail(String contactEmail);
}