package edu.polina.delivery.kafka;

import edu.polina.delivery.domain.OrderProcessorImpl;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.annotation.KafkaListener;

@Slf4j
@AllArgsConstructor
@EnableKafka
@Configuration
public class DeliveryAssignedKafkaConsumer {

    private final OrderProcessorImpl orderProcessor;

    @KafkaListener(
            topics  = "${delivery-assigned-topic}",
            containerFactory = "deliveryAssignedEventListenerFactory"
    )
    public void  listen(DeliveryAssignedEvent event) {
        log.info("Received delivery assigned event: {}", event);
        orderProcessor.processDeliveryAssigned(event);
    }
}
