package com.example.inventory_management.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LowStockResponseDto {

    private Long productId;
    private String productName;
    private Integer quantity;
}