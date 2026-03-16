package com.example.inventory_management.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupplierRequestDto {

    @NotBlank(message = "Supplier name is required")
    private String name;

    @Email(message = "Invalid supplier email")
    @NotBlank(message = "Supplier email is required")
    private String email;

    @NotBlank(message = "Supplier phone is required")
    private String phone;

    @NotBlank(message = "Supplier address is required")
    private String address;
}