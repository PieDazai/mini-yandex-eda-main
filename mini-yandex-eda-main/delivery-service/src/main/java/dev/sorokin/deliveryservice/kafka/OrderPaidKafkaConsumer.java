package dev.sorokin.deliveryservice.kafka;

import dev.sorokin.api.kafka.OrderPaidEvent;
import dev.sorokin.deliveryservice.domain.DeliveryEntityRepository;
import dev.sorokin.deliveryservice.domain.DeliveryProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.annotation.KafkaListener;

@Slf4j
@EnableKafka
@Configuration
@RequiredArgsConstructor
public class OrderPaidKafkaConsumer {

    private final DeliveryProcessor processor;

    @KafkaListener(
            topics = "${order-paid-topic}",
            containerFactory = "orderPaidEventListenerFactory"
    )
    public void listen(OrderPaidEvent event) {
        log.info("Received order paid event: {}", event);
        processor.paidDelivery(event);
    }
}
