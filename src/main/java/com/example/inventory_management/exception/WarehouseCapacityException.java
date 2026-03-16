package com.example.inventory_management.exception;

public class WarehouseCapacityException extends RuntimeException {
    public WarehouseCapacityException(String message) {
        super(message);
    }
}