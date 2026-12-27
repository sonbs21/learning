package dev.lab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class App {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(App.class, args);
        ProductRepository products = context.getBean(ProductRepository.class);
        OrderRepository orders = context.getBean(OrderRepository.class);
        OrderService service = context.getBean(OrderService.class);

        Product ao = products.save(new Product("Áo thun"));
        Long orderId = orders.save(new Order(ao, 2)).getId();

        System.out.println("--- 1. Đọc đơn hàng bằng findById");
        Order order = orders.findById(orderId).orElseThrow();

        System.out.println("--- 2. Class của order.getProduct(): " + order.getProduct().getClass().getName());
        System.out.println("--- 3. Id sản phẩm: " + order.getProduct().getId());
        System.out.println("--- 4. Tên sản phẩm:");
        try {
            System.out.println(order.getProduct().getName());
        } catch (RuntimeException e) {
            System.out.println("LỖI " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }

        System.out.println("--- 5. Gọi service.describe()");
        try {
            System.out.println(service.describe(orderId));
        } catch (RuntimeException e) {
            System.out.println("LỖI " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }

        context.close();
    }
}
