package com.example.inventory_management.controller;

import com.example.inventory_management.dto.WarehouseProductRequestDto;
import com.example.inventory_management.dto.WarehouseRequestDto;
import com.example.inventory_management.model.ProductWarehouse;
import com.example.inventory_management.model.Warehouse;
import com.example.inventory_management.service.WarehouseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/warehouses")
@RequiredArgsConstructor
public class WarehouseController {

    private final WarehouseService warehouseService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Warehouse createWarehouse(@Valid @RequestBody WarehouseRequestDto dto) {
        return warehouseService.createWarehouse(dto);
    }

    @GetMapping
    public List<Warehouse> getAllWarehouses() {
        return warehouseService.getAllWarehouses();
    }

    @GetMapping("/{id}")
    public Warehouse getWarehouseById(@PathVariable Long id) {
        return warehouseService.getWarehouseById(id);
    }

    @PutMapping("/{id}")
    public Warehouse updateWarehouse(@PathVariable Long id,
                                     @Valid @RequestBody WarehouseRequestDto dto) {
        return warehouseService.updateWarehouse(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteWarehouse(@PathVariable Long id) {
        warehouseService.deleteWarehouse(id);
    }

    @PostMapping("/{id}/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductWarehouse assignProductToWarehouse(@PathVariable Long id,
                                                     @Valid @RequestBody WarehouseProductRequestDto dto) {
        return warehouseService.assignProductToWarehouse(id, dto);
    }

    @GetMapping("/{id}/products")
    public List<ProductWarehouse> getProductsInWarehouse(@PathVariable Long id) {
        return warehouseService.getProductsInWarehouse(id);
    }

    @GetMapping("/{id}/stock")
    public List<ProductWarehouse> getWarehouseStock(@PathVariable Long id) {
        return warehouseService.getWarehouseStock(id);
    }
}