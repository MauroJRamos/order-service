package com.example.orderservice.service;

import com.example.orderservice.dto.OrderDTOs.CreateOrderRequest;
import com.example.orderservice.dto.OrderDTOs.OrderResponse;
import com.example.orderservice.exception.OrderNotFoundException;
import com.example.orderservice.model.Order;
import com.example.orderservice.model.OrderRepository;
import com.example.orderservice.model.OrderStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        log.info("[order-service] Criando pedido — produto={}, qty={}, customer={}",
            request.productId(), request.quantity(), request.customerName());

        BigDecimal total = request.unitPrice()
            .multiply(BigDecimal.valueOf(request.quantity()));

        Order order = Order.builder()
            .productId(request.productId())
            .productName(request.productName())
            .quantity(request.quantity())
            .unitPrice(request.unitPrice())
            .total(total)
            .customerName(request.customerName())
            .status(OrderStatus.CONFIRMED)
            .build();

        Order saved = orderRepository.save(order);
        log.info("[order-service] Pedido criado com sucesso — orderId={}, total={}", saved.getId(), total);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> findAll() {
        return orderRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse findById(Long id) {
        return orderRepository.findById(id)
            .map(this::toResponse)
            .orElseThrow(() -> new OrderNotFoundException("Pedido não encontrado: " + id));
    }

    // ── Mapper ────────────────────────────────────────────────────────────────

    private OrderResponse toResponse(Order o) {
        return new OrderResponse(
            o.getId(),
            o.getProductId(),
            o.getProductName(),
            o.getQuantity(),
            o.getUnitPrice(),
            o.getTotal(),
            o.getStatus().name(),
            o.getCustomerName(),
            o.getCreatedAt()
        );
    }
}
