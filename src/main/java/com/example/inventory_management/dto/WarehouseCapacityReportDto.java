package com.example.inventory_management.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WarehouseCapacityReportDto {

    private Long warehouseId;
    private String warehouseName;
    private Integer capacity;
    private Integer usedCapacity;
    private Integer remainingCapacity;
}