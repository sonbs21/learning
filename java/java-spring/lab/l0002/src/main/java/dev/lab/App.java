package dev.lab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

@SpringBootApplication
public class App {

    public static void main(String[] args) {
        System.out.println("1. Khởi động Spring");
        ApplicationContext context = SpringApplication.run(App.class, args);

        System.out.println("2. Xin container bean OrderService");
        OrderService orderService = context.getBean(OrderService.class);
        orderService.placeOrder("an@example.com");
    }
}
