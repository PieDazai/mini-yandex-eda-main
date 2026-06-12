package dev.sorokin.deliveryservice.domain;

import dev.sorokin.api.kafka.DeliveryAssignedEvent;
import dev.sorokin.api.kafka.OrderPaidEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeliveryProcessor {

    private final DeliveryEntityRepository repository;
    private final KafkaTemplate<Long, DeliveryAssignedEvent> kafkaTemplate;

    @Value("${delivery-assigned-topic}")
    private String deliveryAssignedTopic;

    public void paidDelivery(OrderPaidEvent event) {

        var orderId = event.orderId();
        var found = repository.findByOrderId(orderId);
        if (found.isPresent()) {
            log.info("Found order delivery was already assigned={}: {}", event);
            return;
        }
        var assignedDelivery = assignedDelivery(orderId);
        sendDeliveryAssignedEvent(assignedDelivery);
    }

    private void sendDeliveryAssignedEvent(DeliveryEntity assignedDelivery) {
        kafkaTemplate.send(
                deliveryAssignedTopic,
                assignedDelivery.getOrderId(),
                DeliveryAssignedEvent.builder()
                        .orderId(assignedDelivery.getOrderId())
                        .courierName(assignedDelivery.getCourierName())
                        .etaMinutes(assignedDelivery.getEtaMinutes())
                        .build()
        ).thenAccept(res -> {
            log.info("Delivery assigned event sent, deliveryId={}", assignedDelivery.getId());
        });
    }

    private DeliveryEntity assignedDelivery(Long orderId) {

        var entity = new DeliveryEntity();
        entity.setOrderId(orderId);
        entity.setCourierName("courier-" + ThreadLocalRandom.current().nextInt(100));
        entity.setEtaMinutes(ThreadLocalRandom.current().nextInt(10, 45));
        log.info("Delivery was assigned for entity={}", entity);
        return repository.save(entity);
    }
}
