package dev.lab;

import org.springframework.stereotype.Service;

@Service
public class OrderService {

    public OrderService() {
        System.out.println("(Spring gọi new OrderService())");
    }
}
