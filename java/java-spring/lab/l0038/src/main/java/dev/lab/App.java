package dev.lab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class App {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(App.class, args);
        MessageSender sender = context.getBean(MessageSender.class);
        System.out.println(">>> Đang dùng: " + sender.getClass().getSimpleName());
        sender.send("Đơn #1 đã được đặt");
        context.close();
    }
}
