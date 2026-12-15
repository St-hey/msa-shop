package com.example.shop.order;

import com.example.shop.common.ForbiddenException;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final OrderQueryService orderQueryService;
    private final OrderProperties orderProperties;
    private final Environment environment;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody OrderRequest req,
            @RequestHeader(value = "X-Request-Id", required = false) String requestId) {
        log.info("주문 생성 port={} X-Request-Id={} X-User-Id={} productId={}",
                port(), requestId, userId, req.productId());
        return orderService.create(userId, req);
    }

    @GetMapping("/policy")
    public OrderPolicyResponse policy() {
        return new OrderPolicyResponse(orderProperties.getMaxQuantity(), port());
    }

    @GetMapping("/{orderId}")
    public OrderDetailResponse get(@PathVariable String orderId, @RequestHeader("X-User-Id") Long userId) {
        log.info("주문 한 건 조회 port={} orderId={} X-User-Id={}", port(), orderId, userId);
        OrderDetailResponse detail = orderQueryService.getOrder(orderId);
        if (!detail.memberId().equals(userId)) {
            throw new ForbiddenException("본인의 주문만 조회할 수 있습니다");
        }
        return detail;
    }

    @GetMapping
    public List<OrderResponse> list(
            @RequestParam(required = false) Long memberId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestHeader(value = "X-From-Gateway", required = false) String fromGateway,
            @RequestHeader(value = "X-Request-Id", required = false) String requestId) {
        log.info("주문 조회 port={} X-From-Gateway={} X-Request-Id={} memberId={}",
                port(), fromGateway, requestId, memberId);
        return orderService.list(memberId, page, size);
    }

    private String port() {
        return environment.getProperty("local.server.port");
    }
}
