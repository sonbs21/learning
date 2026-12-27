package dev.lab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class App {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(App.class, args);
        OrderService service = context.getBean(OrderService.class);
        service.seed();

        System.out.println("--- Liệt kê mọi đơn hàng kèm dòng hàng");
        service.printAll();

        context.close();
    }
}
