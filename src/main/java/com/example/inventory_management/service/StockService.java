package com.example.inventory_management.service;

import com.example.inventory_management.dto.StockRequestDto;
import com.example.inventory_management.enums.StockTransactionType;
import com.example.inventory_management.exception.InsufficientStockException;
import com.example.inventory_management.exception.ResourceNotFoundException;
import com.example.inventory_management.model.Product;
import com.example.inventory_management.model.StockTransaction;
import com.example.inventory_management.repository.ProductRepository;
import com.example.inventory_management.repository.StockTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StockService {

    private final ProductRepository productRepository;
    private final StockTransactionRepository stockTransactionRepository;

    public StockTransaction stockIn(StockRequestDto dto) {
        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        product.setQuantity(product.getQuantity() + dto.getQuantity());
        productRepository.save(product);

        StockTransaction transaction = StockTransaction.builder()
                .product(product)
                .type(StockTransactionType.IN)
                .quantity(dto.getQuantity())
                .date(LocalDateTime.now())
                .build();

        return stockTransactionRepository.save(transaction);
    }

    public StockTransaction stockOut(StockRequestDto dto) {
        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        if (product.getQuantity() < dto.getQuantity()) {
            throw new InsufficientStockException("Insufficient stock for this product");
        }

        product.setQuantity(product.getQuantity() - dto.getQuantity());
        productRepository.save(product);

        StockTransaction transaction = StockTransaction.builder()
                .product(product)
                .type(StockTransactionType.OUT)
                .quantity(dto.getQuantity())
                .date(LocalDateTime.now())
                .build();

        return stockTransactionRepository.save(transaction);
    }

    public List<StockTransaction> getAllTransactions() {
        return stockTransactionRepository.findAll();
    }

    public List<StockTransaction> getTransactionsByProduct(Long productId) {
        return stockTransactionRepository.findByProductId(productId);
    }
}
