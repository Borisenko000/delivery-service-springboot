package edu.polina.delivery.domain;

import edu.polina.delivery.api.OrderPaymentRequestDto;
import edu.polina.delivery.infastructure.OrderEntity;

public interface OrderProcessor {
    public OrderEntity create(OrderEntity orderEntity);

    public OrderEntity getOrderOrThrow(Long id);

    public OrderEntity processPayment(Long id, OrderPaymentRequestDto request);
}