package com.example.inventory_management.dto;

import com.example.inventory_management.enums.PurchaseOrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderStatusUpdateDto {

    @NotNull(message = "Order status is required")
    private PurchaseOrderStatus status;
}
