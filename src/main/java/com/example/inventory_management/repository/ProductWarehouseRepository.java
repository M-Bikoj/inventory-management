package com.example.inventory_management.repository;

import com.example.inventory_management.model.ProductWarehouse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductWarehouseRepository extends JpaRepository<ProductWarehouse, Long> {

    Optional<ProductWarehouse> findByProductIdAndWarehouseId(Long productId, Long warehouseId);

    List<ProductWarehouse> findByWarehouseId(Long warehouseId);

    List<ProductWarehouse> findByProductId(Long productId);
}