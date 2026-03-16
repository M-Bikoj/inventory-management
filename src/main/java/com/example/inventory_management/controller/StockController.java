package com.example.inventory_management.controller;

import com.example.inventory_management.dto.StockRequestDto;
import com.example.inventory_management.model.StockTransaction;
import com.example.inventory_management.service.StockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stock")
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;

    @PostMapping("/in")
    @ResponseStatus(HttpStatus.CREATED)
    public StockTransaction stockIn(@Valid @RequestBody StockRequestDto dto) {
        return stockService.stockIn(dto);
    }

    @PostMapping("/out")
    @ResponseStatus(HttpStatus.CREATED)
    public StockTransaction stockOut(@Valid @RequestBody StockRequestDto dto) {
        return stockService.stockOut(dto);
    }

    @GetMapping("/transactions")
    public List<StockTransaction> getAllTransactions() {
        return stockService.getAllTransactions();
    }

    @GetMapping("/product/{id}")
    public List<StockTransaction> getTransactionsByProduct(@PathVariable Long id) {
        return stockService.getTransactionsByProduct(id);
    }
}