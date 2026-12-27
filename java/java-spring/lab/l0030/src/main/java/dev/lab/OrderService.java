package dev.lab;

import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final ProductRepository products;
    private final OrderRepository orders;
    private final WarehouseNotifier notifier;

    public OrderService(ProductRepository products, OrderRepository orders, WarehouseNotifier notifier) {
        this.products = products;
        this.orders = orders;
        this.notifier = notifier;
    }

    // Đặt hàng = 3 việc: trừ kho, báo kho, lưu đơn.
    public Order place(Long productId, int quantity) {
        Product product = products.findById(productId).orElseThrow();
        product.take(quantity);                                   // ① trừ kho
        products.save(product);
        notifier.notifyWarehouse(quantity + " x " + product.getName());   // ② báo kho
        return orders.save(new Order(product, quantity));         // ③ lưu đơn
    }
}
