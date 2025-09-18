package com.ecommerce.orderms.repository;

import com.ecommerce.orderms.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByWarehouseWarehouseIdAndProductProductId(Long warehouseId, Long productId);

    List<Inventory> findByWarehouseWarehouseId(Long warehouseId);

    List<Inventory> findByProductProductId(Long productId);

    @Query("SELECT i FROM Inventory i WHERE i.quantityOnHand > 0")
    List<Inventory> findWithAvailableStock();

    @Query("SELECT i FROM Inventory i WHERE i.quantityOnHand - i.reservedQty > 0")
    List<Inventory> findWithAvailableQuantity();

    @Query("SELECT i FROM Inventory i WHERE i.quantityOnHand - i.reservedQty >= :minQuantity")
    List<Inventory> findWithMinimumAvailableQuantity(@Param("minQuantity") Long minQuantity);

    @Query("SELECT SUM(i.quantityOnHand) FROM Inventory i WHERE i.product.productId = :productId")
    Long getTotalStockByProductId(@Param("productId") Long productId);

    @Query("SELECT SUM(i.quantityOnHand - i.reservedQty) FROM Inventory i WHERE i.product.productId = :productId")
    Long getAvailableStockByProductId(@Param("productId") Long productId);

    @Modifying
    @Query("UPDATE Inventory i SET i.reservedQty = i.reservedQty + :quantity WHERE i.warehouse.warehouseId = :warehouseId AND i.product.productId = :productId")
    int reserveInventory(@Param("warehouseId") Long warehouseId, 
                        @Param("productId") Long productId, 
                        @Param("quantity") Long quantity);

    @Modifying
    @Query("UPDATE Inventory i SET i.quantityOnHand = i.quantityOnHand - :quantity, i.reservedQty = i.reservedQty - :quantity WHERE i.warehouse.warehouseId = :warehouseId AND i.product.productId = :productId")
    int fulfillInventory(@Param("warehouseId") Long warehouseId, 
                        @Param("productId") Long productId, 
                        @Param("quantity") Long quantity);
}