package edu.polina.delivery.domain;

import edu.polina.delivery.api.OrderPaymentRequestDto;
import edu.polina.delivery.external.PaymentHttpClient;
import edu.polina.delivery.http.order.OrderStatus;
import edu.polina.delivery.http.payment.CreatePaymentRequestDto;
import edu.polina.delivery.http.payment.CreatePaymentResponseDto;
import edu.polina.delivery.http.payment.PaymentStatus;
import edu.polina.delivery.infastructure.OrderItemEntity;
import edu.polina.delivery.infastructure.OrderRepository;
import edu.polina.delivery.infastructure.OrderEntity;
import edu.polina.delivery.kafka.DeliveryAssignedEvent;
import edu.polina.delivery.kafka.OrderPaidEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@RequiredArgsConstructor
@Service
public class OrderProcessorImpl implements OrderProcessor{
    private final OrderRepository repository;
    private final PaymentHttpClient paymentHttpClient;
    private final KafkaTemplate<Long, OrderPaidEvent> kafkaTemplate;

    @Value("${order-paid-topic}")
    private String orderPaidTopic;

    public OrderEntity create(OrderEntity entity) {
        entity.setOrderStatus(OrderStatus.PAYMENT_PENDING);
        calculatePricingForOrder(entity);
        return repository.save(entity);
    }

    public OrderEntity getOrderOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Entity with id %s not found".formatted(id)
                ));
    }

    private void calculatePricingForOrder(OrderEntity entity) {
        BigDecimal totalPrice = BigDecimal.ZERO;
        for (OrderItemEntity item : entity.getItems()) {
            var randomPrice = ThreadLocalRandom.current().nextDouble(100, 5000);
            item.setPriceAtPurchase(BigDecimal.valueOf(randomPrice));
            totalPrice = item.getPriceAtPurchase()
                    .multiply(BigDecimal.valueOf(item.getQuantity()))
                    .add(totalPrice);
        }
        entity.setTotalAmount(totalPrice);
    }

    public OrderEntity processPayment(
            Long id,
            OrderPaymentRequestDto request
    ) {
        var entity = getOrderOrThrow(id);
        if(!entity.getOrderStatus().equals(OrderStatus.PAYMENT_PENDING)) {
            throw new RuntimeException("Order must be in status PENDING_PAYMENT");
        }
        var response = paymentHttpClient.createPayment(CreatePaymentRequestDto.builder()
                        .orderId(id)
                        .paymentMethod(request.paymentMethod())
                        .amount(entity.getTotalAmount())
                .build());
        var status = response.paymentStatus().equals(PaymentStatus.PAYMENT_SUCCEEDED)
                ? OrderStatus.PAID
                : OrderStatus.CANCELED;
        entity.setOrderStatus(status);
        var saved = repository.save(entity);
        sendOrderPaidEvent(entity, response);
        return saved;
    }

    private void sendOrderPaidEvent(
            OrderEntity entity,
            CreatePaymentResponseDto response) {
        kafkaTemplate.send(
                orderPaidTopic,
                entity.getId(),
                OrderPaidEvent.builder()
                        .orderId(entity.getId())
                        .amount(entity.getTotalAmount())
                        .paymentMethod(response.paymentMethod())
                        .build()
        ).thenAccept(result -> {
            log.info("Order Paid event sent: id = {}", entity.getId());
        });
    }

    public void processDeliveryAssigned(DeliveryAssignedEvent event) {
        var order = getOrderOrThrow(event.orderId());
        if (!order.getOrderStatus().equals(OrderStatus.PAID)) {
            processIncorrectDeliveryState(order);
            return;
        }
        order.setOrderStatus(OrderStatus.DELIVERY_ASSIGNED);
        order.setCourierName(event.courierName());
        order.setEtaMinutes(event.etaMinutes());
        repository.save(order);
        log.info("Order delivery assigned pocessed: orderId={}", order.getId());
    }

    public void processIncorrectDeliveryState(OrderEntity order) {
        if (order.getOrderStatus().equals(OrderStatus.DELIVERY_ASSIGNED)) {
            log.info("Order delivery already processed: orderId = {}", order.getId());
        }
        else {
            log.error("Trying to assign delivery but order have incorrect state: orderId = {}", order.getId());
        }
    }
}
