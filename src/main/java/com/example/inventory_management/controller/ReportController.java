package com.example.inventory_management.controller;

import com.example.inventory_management.dto.LowStockResponseDto;
import com.example.inventory_management.dto.ReportSummaryDto;
import com.example.inventory_management.dto.WarehouseCapacityReportDto;
import com.example.inventory_management.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/summary")
    public ReportSummaryDto getSummaryReport() {
        return reportService.getSummaryReport();
    }

    @GetMapping("/low-stock")
    public List<LowStockResponseDto> getLowStockProducts(@RequestParam Integer threshold) {
        return reportService.getLowStockProducts(threshold);
    }

    @GetMapping("/warehouse-capacity")
    public List<WarehouseCapacityReportDto> getWarehouseCapacityReport() {
        return reportService.getWarehouseCapacityReport();
    }
}