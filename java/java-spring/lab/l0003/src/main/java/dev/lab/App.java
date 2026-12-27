package dev.lab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

@SpringBootApplication
public class App {

    public static void main(String[] args) {
        ApplicationContext context = SpringApplication.run(App.class, args);

        context.getBean(OrderService.class).placeOrder("an@example.com");
        context.getBean(NotificationService.class).broadcast("an@example.com", "Giảm 50% hôm nay!");
    }
}
