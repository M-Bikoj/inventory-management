package com.example.inventory_management.controller;

import com.example.inventory_management.dto.OrderStatusUpdateDto;
import com.example.inventory_management.dto.PurchaseOrderRequestDto;
import com.example.inventory_management.model.PurchaseOrder;
import com.example.inventory_management.service.PurchaseOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PurchaseOrder createOrder(@Valid @RequestBody PurchaseOrderRequestDto dto) {
        return purchaseOrderService.createOrder(dto);
    }

    @GetMapping
    public List<PurchaseOrder> getAllOrders() {
        return purchaseOrderService.getAllOrders();
    }

    @GetMapping("/{id}")
    public PurchaseOrder getOrderById(@PathVariable Long id) {
        return purchaseOrderService.getOrderById(id);
    }

    @PatchMapping("/{id}/status")
    public PurchaseOrder updateOrderStatus(@PathVariable Long id,
                                           @Valid @RequestBody OrderStatusUpdateDto dto) {
        return purchaseOrderService.updateOrderStatus(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOrder(@PathVariable Long id) {
        purchaseOrderService.deleteOrder(id);
    }

    @GetMapping("/supplier/{id}")
    public List<PurchaseOrder> getOrdersBySupplier(@PathVariable Long id) {
        return purchaseOrderService.getOrdersBySupplier(id);
    }
}