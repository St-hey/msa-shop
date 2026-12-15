package com.example.shop.common;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChaosInterceptor implements HandlerInterceptor {

    private final ChaosProperties chaosProperties;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        long delayMs = chaosProperties.getDelayMs();
        if (delayMs > 0) {
            Thread.sleep(delayMs);
        }
        int errorRate = chaosProperties.getErrorRate();
        if (errorRate > 0 && ThreadLocalRandom.current().nextInt(100) < errorRate) {
            log.warn("실습용 장애 스위치: 오류를 돌려준다 {} {}", request.getMethod(), request.getRequestURI());
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "실습용 장애 스위치");
            return false;
        }
        return true;
    }
}
