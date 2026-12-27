package dev.lab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class App {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(App.class, args);
        OrderService service = context.getBean(OrderService.class);
        OrderRepository orders = context.getBean(OrderRepository.class);
        OrderItemRepository items = context.getBean(OrderItemRepository.class);

        System.out.println("--- 1. Đặt một đơn có 2 dòng hàng");
        Long orderId = service.placeCart();

        System.out.println("--- 2. Trong database có " + orders.count() + " đơn, " + items.count() + " dòng hàng");

        System.out.println("--- 3. Đọc lại đơn hàng");
        System.out.println(service.describe(orderId));

        context.close();
    }
}
