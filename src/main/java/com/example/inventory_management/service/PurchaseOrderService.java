package com.example.inventory_management.service;

import com.example.inventory_management.dto.OrderItemRequestDto;
import com.example.inventory_management.dto.OrderStatusUpdateDto;
import com.example.inventory_management.dto.PurchaseOrderRequestDto;
import com.example.inventory_management.enums.PurchaseOrderStatus;
import com.example.inventory_management.enums.StockTransactionType;
import com.example.inventory_management.exception.InsufficientStockException;
import com.example.inventory_management.exception.InvalidStatusTransitionException;
import com.example.inventory_management.exception.ResourceNotFoundException;
import com.example.inventory_management.model.OrderItem;
import com.example.inventory_management.model.Product;
import com.example.inventory_management.model.PurchaseOrder;
import com.example.inventory_management.model.StockTransaction;
import com.example.inventory_management.model.Supplier;
import com.example.inventory_management.repository.OrderItemRepository;
import com.example.inventory_management.repository.ProductRepository;
import com.example.inventory_management.repository.PurchaseOrderRepository;
import com.example.inventory_management.repository.StockTransactionRepository;
import com.example.inventory_management.repository.SupplierRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final OrderItemRepository orderItemRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final StockTransactionRepository stockTransactionRepository;

    public PurchaseOrder createOrder(PurchaseOrderRequestDto dto) {
        Supplier supplier = supplierRepository.findById(dto.getSupplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));

        PurchaseOrder order = PurchaseOrder.builder()
                .supplier(supplier)
                .status(PurchaseOrderStatus.PENDING)
                .orderDate(LocalDateTime.now())
                .totalAmount(BigDecimal.ZERO)
                .build();

        PurchaseOrder savedOrder = purchaseOrderRepository.save(order);

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequestDto itemDto : dto.getItems()) {
            Product product = productRepository.findById(itemDto.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

            OrderItem orderItem = OrderItem.builder()
                    .purchaseOrder(savedOrder)
                    .product(product)
                    .quantity(itemDto.getQuantity())
                    .unitPrice(itemDto.getUnitPrice())
                    .build();

            orderItemRepository.save(orderItem);

            BigDecimal itemTotal = itemDto.getUnitPrice()
                    .multiply(BigDecimal.valueOf(itemDto.getQuantity()));

            totalAmount = totalAmount.add(itemTotal);
        }

        savedOrder.setTotalAmount(totalAmount);
        return purchaseOrderRepository.save(savedOrder);
    }

    public List<PurchaseOrder> getAllOrders() {
        return purchaseOrderRepository.findAll();
    }

    public PurchaseOrder getOrderById(Long id) {
        return purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found"));
    }

    public List<PurchaseOrder> getOrdersBySupplier(Long supplierId) {
        supplierRepository.findById(supplierId)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));

        return purchaseOrderRepository.findBySupplierId(supplierId);
    }

    public void deleteOrder(Long id) {
        PurchaseOrder order = getOrderById(id);

        List<OrderItem> items = orderItemRepository.findByPurchaseOrderId(order.getId());
        orderItemRepository.deleteAll(items);

        purchaseOrderRepository.delete(order);
    }

    @Transactional
    public PurchaseOrder updateOrderStatus(Long orderId, OrderStatusUpdateDto dto) {
        PurchaseOrder order = getOrderById(orderId);
        PurchaseOrderStatus currentStatus = order.getStatus();
        PurchaseOrderStatus newStatus = dto.getStatus();

        validateStatusTransition(currentStatus, newStatus);

        if (newStatus == PurchaseOrderStatus.RECEIVED) {
            handleReceivedOrder(order);
        }

        if (currentStatus == PurchaseOrderStatus.RECEIVED && newStatus == PurchaseOrderStatus.CANCELLED) {
            handleCancelReceivedOrder(order);
        }

        order.setStatus(newStatus);
        return purchaseOrderRepository.save(order);
    }

    private void validateStatusTransition(PurchaseOrderStatus currentStatus, PurchaseOrderStatus newStatus) {
        boolean valid = switch (currentStatus) {
            case PENDING -> newStatus == PurchaseOrderStatus.CONFIRMED
                    || newStatus == PurchaseOrderStatus.CANCELLED;
            case CONFIRMED -> newStatus == PurchaseOrderStatus.RECEIVED;
            case RECEIVED -> newStatus == PurchaseOrderStatus.CANCELLED;
            case CANCELLED -> false;
        };

        if (!valid) {
            throw new InvalidStatusTransitionException(
                    "Invalid status transition from " + currentStatus + " to " + newStatus
            );
        }
    }

    private void handleReceivedOrder(PurchaseOrder order) {
        List<OrderItem> items = orderItemRepository.findByPurchaseOrderId(order.getId());

        for (OrderItem item : items) {
            Product product = item.getProduct();

            product.setQuantity(product.getQuantity() + item.getQuantity());
            productRepository.save(product);

            StockTransaction transaction = StockTransaction.builder()
                    .product(product)
                    .type(StockTransactionType.IN)
                    .quantity(item.getQuantity())
                    .date(LocalDateTime.now())
                    .build();

            stockTransactionRepository.save(transaction);
        }
    }

    private void handleCancelReceivedOrder(PurchaseOrder order) {
        List<OrderItem> items = orderItemRepository.findByPurchaseOrderId(order.getId());

        for (OrderItem item : items) {
            Product product = item.getProduct();

            if (product.getQuantity() < item.getQuantity()) {
                throw new InsufficientStockException(
                        "Cannot cancel received order because stock is insufficient for product: "
                                + product.getName()
                );
            }

            product.setQuantity(product.getQuantity() - item.getQuantity());
            productRepository.save(product);

            StockTransaction transaction = StockTransaction.builder()
                    .product(product)
                    .type(StockTransactionType.OUT)
                    .quantity(item.getQuantity())
                    .date(LocalDateTime.now())
                    .build();

            stockTransactionRepository.save(transaction);
        }
    }
}