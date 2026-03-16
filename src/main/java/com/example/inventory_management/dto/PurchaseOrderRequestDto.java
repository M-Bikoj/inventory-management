package com.example.inventory_management.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PurchaseOrderRequestDto {

    @NotNull(message = "Supplier id is required")
    private Long supplierId;

    @Valid
    @NotEmpty(message = "Order items are required")
    private List<OrderItemRequestDto> items;
}