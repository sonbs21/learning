package dev.lab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

@SpringBootApplication
public class App {

    public static void main(String[] args) {
        System.out.println("1. Khởi động Spring");
        ApplicationContext context = SpringApplication.run(App.class, args);

        System.out.println("2. App đang chạy, dùng bean");
        context.getBean(MessageSender.class).send("an@example.com", "Xin chào!");
        context.getBean(ShoppingCart.class);

        System.out.println("3. Hết main, app sắp tắt");
    }
}
