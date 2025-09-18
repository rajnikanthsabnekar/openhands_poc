package com.ecommerce.orderms.repository;

import com.ecommerce.orderms.entity.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {

    Optional<Warehouse> findByName(String name);

    List<Warehouse> findByLocationContainingIgnoreCase(String location);

    List<Warehouse> findByNameContainingIgnoreCase(String name);

    @Query("SELECT w FROM Warehouse w WHERE w.capacity >= :minCapacity")
    List<Warehouse> findByMinimumCapacity(@Param("minCapacity") Long minCapacity);

    @Query("SELECT w FROM Warehouse w WHERE w.capacity BETWEEN :minCapacity AND :maxCapacity")
    List<Warehouse> findByCapacityRange(@Param("minCapacity") Long minCapacity, 
                                        @Param("maxCapacity") Long maxCapacity);

    @Query("SELECT COUNT(i) FROM Inventory i WHERE i.warehouse.warehouseId = :warehouseId")
    long countInventoryItemsByWarehouseId(@Param("warehouseId") Long warehouseId);

    boolean existsByName(String name);
}