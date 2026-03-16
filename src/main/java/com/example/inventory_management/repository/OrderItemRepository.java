package com.example.inventory_management.repository;

import com.example.inventory_management.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByPurchaseOrderId(Long purchaseOrderId);
}