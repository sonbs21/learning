package dev.lab;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final OrderRepository orders;
    private final ProductRepository products;

    public OrderService(OrderRepository orders, ProductRepository products) {
        this.orders = orders;
        this.products = products;
    }

    // Một đơn, hai dòng hàng.
    @Transactional
    public Long placeCart() {
        Product ao = products.save(new Product("Áo thun"));
        Product mu = products.save(new Product("Mũ lưỡi trai"));
        Order order = new Order();
        order.addItem(ao, 2);
        order.addItem(mu, 1);
        return orders.save(order).getId();
    }

    @Transactional
    public String describe(Long orderId) {
        return orders.findById(orderId).orElseThrow().getItems().toString();
    }
}
