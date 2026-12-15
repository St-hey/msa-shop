package com.example.shop.common;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "shop.chaos")
@Getter
@Setter
public class ChaosProperties {

    private long delayMs = 0;
}
