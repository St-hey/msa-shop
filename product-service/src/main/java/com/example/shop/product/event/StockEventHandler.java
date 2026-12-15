package com.example.shop.product.event;

import com.example.shop.product.Product;
import com.example.shop.product.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class StockEventHandler {

    private final ProductRepository productRepository;
    private final ProcessedEventRepository processedEventRepository;

    @KafkaListener(topics = "order-cancelled", properties =
            "spring.json.value.default.type=com.example.shop.product.event.OrderCancelledEvent")
    @Transactional
    public void onOrderCancelled(OrderCancelledEvent event) {
        if (processedEventRepository.existsById(event.eventId())) {
            log.info("이미 처리한 이벤트라 건너뛴다 eventId={}", event.eventId());
            return;
        }
        processedEventRepository.save(new ProcessedEvent(event.eventId()));

        if ("STOCK_REJECTED".equals(event.reason())) {
            log.info("재고를 줄인 적이 없어 그대로 둔다 orderId={}", event.orderId());
            return;
        }
        Product product = productRepository.findById(event.productId()).orElseThrow();
        product.increaseStock(event.quantity());
        log.info("재고 복구 orderId={} productId={} quantity={} 남은 재고={} eventId={}",
                event.orderId(), event.productId(), event.quantity(), product.getStock(), event.eventId());
    }
}
