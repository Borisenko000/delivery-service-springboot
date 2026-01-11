package edu.polina.delivery.kafka;

import edu.polina.delivery.domain.DeliveryEntityRepository;
import edu.polina.delivery.domain.DeliveryProcessor;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.annotation.KafkaListener;

@Slf4j
@AllArgsConstructor
@EnableKafka
@Configuration
public class OrderPaidKafkaConsumer {

    private final DeliveryProcessor deliveryProcessor;
    private final DeliveryEntityRepository deliveryEntityRepository;

    @KafkaListener(
            topics  = "${order-paid-topic}",
            containerFactory = "orderPaidEventListenerFactory"
    )
    public void  listen(OrderPaidEvent event) {
        log.info("Received order paid event: {}", event);
        deliveryProcessor.processOrderPaid(event);
    }
}
