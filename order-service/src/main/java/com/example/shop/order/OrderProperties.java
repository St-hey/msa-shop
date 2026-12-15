package com.example.shop.order;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "order")
@Getter
@Setter
public class OrderProperties {

    private int maxQuantity = 5;
}
