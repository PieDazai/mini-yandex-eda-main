package dev.sorokin.orderservice.kafka;

import dev.sorokin.api.kafka.DeliveryAssignedEvent;
import dev.sorokin.api.kafka.OrderPaidEvent;
import dev.sorokin.orderservice.domain.OrderProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.annotation.KafkaListener;

@Slf4j
@EnableKafka
@Configuration
@RequiredArgsConstructor
public class DeliveryKafkaConsumer {

    private final OrderProcessor processor;

    @KafkaListener(
            topics = "${delivery-assigned-topic}",
            containerFactory = "deliveryAssignedEventListenerFactory"
    )
    public void listen(DeliveryAssignedEvent event) {
        log.info("Received delivery assigned event: {}", event);
        processor.processDeliveryAssigned(event);
    }
}
