package com.example.shop.product;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "shop.product")
@Getter
@Setter
public class ProductProperties {

    private long stockDelayMs = 0;
}
