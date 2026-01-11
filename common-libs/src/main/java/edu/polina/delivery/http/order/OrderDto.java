package edu.polina.delivery.http.order;

import java.math.BigDecimal;
import java.util.Set;

public record OrderDto(
        Long id,
        Long customerId,
        String address,
        OrderStatus status,
        BigDecimal totalAmount,
        Set<OrderItemDto> items
) {}