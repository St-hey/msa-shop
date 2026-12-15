package com.example.shop.order;

import com.example.shop.common.BadRequestException;
import com.example.shop.order.client.ProductGateway;
import com.example.shop.order.client.ProductResponse;
import com.example.shop.order.event.OrderEventPublisher;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final ProductGateway productGateway;
    private final OrderRepository orderRepository;
    private final OrderProperties orderProperties;
    private final OrderEventPublisher orderEventPublisher;
    private final OrderMetrics orderMetrics;

    @Transactional
    public OrderResponse create(Long memberId, OrderRequest req) {
        if (req.quantity() > orderProperties.getMaxQuantity()) {
            throw new BadRequestException("한 번에 " + orderProperties.getMaxQuantity() + "개까지 주문할 수 있습니다");
        }
        ProductResponse product = productGateway.getProduct(req.productId());
        Order order = orderRepository.save(
                Order.of(memberId, product.id(), product.price(), req.quantity(), req.address()));
        orderEventPublisher.orderCreated(order);
        orderMetrics.orderCreated();
        return OrderResponse.from(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> list(Long memberId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Order> orders = memberId == null
                ? orderRepository.findAll(pageable)
                : orderRepository.findByMemberId(memberId, pageable);
        return orders.stream().map(OrderResponse::from).toList();
    }
}
