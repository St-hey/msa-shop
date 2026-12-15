package com.example.shop.product.event;

import com.example.shop.product.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventListener {

    private final ProductService productService;
    private final ProcessedEventRepository processedEventRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @KafkaListener(topics = "order-created", properties =
            "spring.json.value.default.type=com.example.shop.product.event.OrderCreatedEvent")
    @Transactional
    public void onOrderCreated(OrderCreatedEvent event) {
        log.info("받은 메시지: {}", event);
        if (processedEventRepository.existsById(event.eventId())) {
            log.info("이미 처리한 이벤트라 건너뛴다 eventId={}", event.eventId());
            return;
        }
        processedEventRepository.save(new ProcessedEvent(event.eventId()));

        if (!productService.tryDecreaseStock(event.productId(), event.quantity())) {
            kafkaTemplate.send("stock-rejected", event.orderId(), StockRejectedEvent.of(event));
        }
    }
}
