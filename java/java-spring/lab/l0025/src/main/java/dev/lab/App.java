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

        // 3 sản phẩm, mỗi sản phẩm một đơn hàng
        orders.save(new Order(products.save(new Product("Áo thun", 150000)), 2));
        orders.save(new Order(products.save(new Product("Quần jean", 450000)), 1));
        orders.save(new Order(products.save(new Product("Mũ lưỡi trai", 90000)), 3));

        System.out.println("--- Đọc tất cả đơn hàng");
        orders.findAll().forEach(System.out::println);

        context.close();
    }
}
