package dev.lab;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class ShoppingCart {

    @PostConstruct
    public void init() {
        System.out.println("[giỏ] @PostConstruct");
    }

    @PreDestroy
    public void cleanup() {
        System.out.println("[giỏ] @PreDestroy");
    }
}
