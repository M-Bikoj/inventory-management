package com.example.inventory_management.service;

import com.example.inventory_management.dto.SupplierRequestDto;
import com.example.inventory_management.exception.DuplicateResourceException;
import com.example.inventory_management.exception.ResourceNotFoundException;
import com.example.inventory_management.model.Supplier;
import com.example.inventory_management.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public Supplier createSupplier(SupplierRequestDto dto) {

        if (supplierRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("Supplier email already exists");
        }

        Supplier supplier = Supplier.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .address(dto.getAddress())
                .build();

        return supplierRepository.save(supplier);
    }

    public List<Supplier> getAllSuppliers() {
        return supplierRepository.findAll();
    }

    public Supplier getSupplierById(Long id) {

        return supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
    }

    public Supplier updateSupplier(Long id, SupplierRequestDto dto) {

        Supplier supplier = getSupplierById(id);

        supplier.setName(dto.getName());
        supplier.setEmail(dto.getEmail());
        supplier.setPhone(dto.getPhone());
        supplier.setAddress(dto.getAddress());

        return supplierRepository.save(supplier);
    }

    public void deleteSupplier(Long id) {

        Supplier supplier = getSupplierById(id);

        supplierRepository.delete(supplier);
    }
}