package com.example.orderservice.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OrderDTOs {

    /**
     * Payload recebido do product-service para criar o pedido.
     */
    public record CreateOrderRequest(
        @NotNull Long productId,
        @NotBlank String productName,
        @NotNull @Min(1) Integer quantity,
        @NotNull @Positive BigDecimal unitPrice,
        @NotBlank String customerName
    ) {}

    /**
     * Resposta devolvida ao product-service após criar o pedido.
     */
    public record OrderResponse(
        Long orderId,
        Long productId,
        String productName,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal total,
        String status,
        String customerName,
        LocalDateTime createdAt
    ) {}
}
