package com.example.inventory_management.service;

import com.example.inventory_management.dto.LowStockResponseDto;
import com.example.inventory_management.dto.ReportSummaryDto;
import com.example.inventory_management.dto.WarehouseCapacityReportDto;
import com.example.inventory_management.exception.ResourceNotFoundException;
import com.example.inventory_management.model.Product;
import com.example.inventory_management.model.ProductWarehouse;
import com.example.inventory_management.model.Warehouse;
import com.example.inventory_management.repository.CategoryRepository;
import com.example.inventory_management.repository.ProductRepository;
import com.example.inventory_management.repository.ProductWarehouseRepository;
import com.example.inventory_management.repository.PurchaseOrderRepository;
import com.example.inventory_management.repository.SupplierRepository;
import com.example.inventory_management.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final ProductWarehouseRepository productWarehouseRepository;

    public ReportSummaryDto getSummaryReport() {
        return ReportSummaryDto.builder()
                .totalCategories(categoryRepository.count())
                .totalSuppliers(supplierRepository.count())
                .totalProducts(productRepository.count())
                .totalWarehouses(warehouseRepository.count())
                .totalOrders(purchaseOrderRepository.count())
                .build();
    }

    public List<LowStockResponseDto> getLowStockProducts(Integer threshold) {
        return productRepository.findAll().stream()
                .filter(product -> product.getQuantity() <= threshold)
                .map(product -> LowStockResponseDto.builder()
                        .productId(product.getId())
                        .productName(product.getName())
                        .quantity(product.getQuantity())
                        .build())
                .toList();
    }

    public List<WarehouseCapacityReportDto> getWarehouseCapacityReport() {
        return warehouseRepository.findAll().stream()
                .map(this::buildWarehouseCapacityReport)
                .toList();
    }

    private WarehouseCapacityReportDto buildWarehouseCapacityReport(Warehouse warehouse) {
        List<ProductWarehouse> mappings = productWarehouseRepository.findByWarehouseId(warehouse.getId());

        int usedCapacity = mappings.stream()
                .mapToInt(ProductWarehouse::getQuantity)
                .sum();

        int remainingCapacity = warehouse.getCapacity() - usedCapacity;

        return WarehouseCapacityReportDto.builder()
                .warehouseId(warehouse.getId())
                .warehouseName(warehouse.getName())
                .capacity(warehouse.getCapacity())
                .usedCapacity(usedCapacity)
                .remainingCapacity(remainingCapacity)
                .build();
    }
}