package com.example.shop.gateway.filter;

import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class LoggingGatewayFilterFactory
        extends AbstractGatewayFilterFactory<LoggingGatewayFilterFactory.Config> {

    public LoggingGatewayFilterFactory() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest req = exchange.getRequest();
            log.info("[{}] 요청 {} {}", config.getLabel(), req.getMethod(), req.getURI().getPath());
            return chain.filter(exchange).then(Mono.fromRunnable(() ->
                    log.info("[{}] 응답 {}", config.getLabel(), exchange.getResponse().getStatusCode())));
        };
    }

    @Getter
    @Setter
    public static class Config {

        private String label;
    }
}
