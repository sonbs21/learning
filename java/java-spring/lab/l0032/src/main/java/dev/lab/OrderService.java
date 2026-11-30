package dev.lab;

import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final OrderRepository orders;

    public OrderService(OrderRepository orders) {
        this.orders = orders;
    }

    // Mô tả một đơn hàng: "2 x Áo thun"
    public String describe(Long orderId) {
        Order order = orders.findById(orderId).orElseThrow();
        return order.getQuantity() + " x " + order.getProduct().getName();
    }
}
