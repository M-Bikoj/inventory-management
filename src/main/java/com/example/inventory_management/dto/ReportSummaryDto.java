package com.example.inventory_management.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportSummaryDto {

    private Long totalCategories;
    private Long totalSuppliers;
    private Long totalProducts;
    private Long totalWarehouses;
    private Long totalOrders;
}