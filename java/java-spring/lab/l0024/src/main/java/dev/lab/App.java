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

        System.out.println("--- 1. Lưu sản phẩm và một đơn hàng trỏ tới nó");
        Product ao = products.save(new Product("Áo thun", 150000));
        Order don = orders.save(new Order(ao, 2));

        System.out.println("--- 2. Đọc lại đơn hàng");
        System.out.println(orders.findById(don.getId()).orElseThrow());

        System.out.println("--- 3. Đổi tên sản phẩm, rồi đọc lại đơn hàng");
        ao.rename("Áo thun cotton");
        products.save(ao);
        System.out.println(orders.findById(don.getId()).orElseThrow());

        System.out.println("--- 4. Xoá sản phẩm đang có đơn hàng trỏ tới");
        try {
            products.deleteById(ao.getId());
        } catch (Exception e) {
            System.out.println("Không xoá được: " + e.getClass().getSimpleName());
        }

        context.close();
    }
}
