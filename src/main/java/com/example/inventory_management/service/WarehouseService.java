package com.example.inventory_management.service;

import com.example.inventory_management.dto.WarehouseProductRequestDto;
import com.example.inventory_management.dto.WarehouseRequestDto;
import com.example.inventory_management.exception.ResourceNotFoundException;
import com.example.inventory_management.exception.WarehouseCapacityException;
import com.example.inventory_management.model.Product;
import com.example.inventory_management.model.ProductWarehouse;
import com.example.inventory_management.model.Warehouse;
import com.example.inventory_management.repository.ProductRepository;
import com.example.inventory_management.repository.ProductWarehouseRepository;
import com.example.inventory_management.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final ProductRepository productRepository;
    private final ProductWarehouseRepository productWarehouseRepository;

    public Warehouse createWarehouse(WarehouseRequestDto dto) {
        Warehouse warehouse = Warehouse.builder()
                .name(dto.getName())
                .location(dto.getLocation())
                .capacity(dto.getCapacity())
                .build();

        return warehouseRepository.save(warehouse);
    }

    public List<Warehouse> getAllWarehouses() {
        return warehouseRepository.findAll();
    }

    public Warehouse getWarehouseById(Long id) {
        return warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found"));
    }

    public Warehouse updateWarehouse(Long id, WarehouseRequestDto dto) {
        Warehouse warehouse = getWarehouseById(id);

        warehouse.setName(dto.getName());
        warehouse.setLocation(dto.getLocation());
        warehouse.setCapacity(dto.getCapacity());

        return warehouseRepository.save(warehouse);
    }

    public void deleteWarehouse(Long id) {
        Warehouse warehouse = getWarehouseById(id);
        warehouseRepository.delete(warehouse);
    }

    public ProductWarehouse assignProductToWarehouse(Long warehouseId, WarehouseProductRequestDto dto) {
        Warehouse warehouse = getWarehouseById(warehouseId);

        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        int usedCapacity = getUsedCapacity(warehouseId);
        int remainingCapacity = warehouse.getCapacity() - usedCapacity;

        ProductWarehouse existingMapping = productWarehouseRepository
                .findByProductIdAndWarehouseId(product.getId(), warehouse.getId())
                .orElse(null);

        if (existingMapping != null) {
            if (dto.getQuantity() > remainingCapacity) {
                throw new WarehouseCapacityException("Warehouse capacity exceeded");
            }

            existingMapping.setQuantity(existingMapping.getQuantity() + dto.getQuantity());
            return productWarehouseRepository.save(existingMapping);
        }

        if (dto.getQuantity() > remainingCapacity) {
            throw new WarehouseCapacityException("Warehouse capacity exceeded");
        }

        ProductWarehouse productWarehouse = ProductWarehouse.builder()
                .product(product)
                .warehouse(warehouse)
                .quantity(dto.getQuantity())
                .build();

        return productWarehouseRepository.save(productWarehouse);
    }

    public List<ProductWarehouse> getProductsInWarehouse(Long warehouseId) {
        getWarehouseById(warehouseId);
        return productWarehouseRepository.findByWarehouseId(warehouseId);
    }

    public List<ProductWarehouse> getWarehouseStock(Long warehouseId) {
        getWarehouseById(warehouseId);
        return productWarehouseRepository.findByWarehouseId(warehouseId);
    }

    public int getUsedCapacity(Long warehouseId) {
        List<ProductWarehouse> productWarehouses = productWarehouseRepository.findByWarehouseId(warehouseId);

        return productWarehouses.stream()
                .mapToInt(ProductWarehouse::getQuantity)
                .sum();
    }
}