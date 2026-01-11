package edu.polina.delivery.http.order;


public record OrderItemRequestDto(
        Long itemId,
        Integer quantity,
        String name
) {}
