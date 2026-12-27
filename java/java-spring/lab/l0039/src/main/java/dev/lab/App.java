package dev.lab;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class App implements CommandLineRunner {
    private final OrderService orders;

    public App(OrderService orders) { this.orders = orders; }

    @Override
    public void run(String... args) throws Exception {
        long start = System.currentTimeMillis();
        for (int id = 1; id <= 3; id++) {
            orders.place(id);
        }
        System.out.println(">>> Khách chờ: " + (System.currentTimeMillis() - start) + " ms");
        Thread.sleep(2500); // chờ cho email gửi nền (nếu có) kịp in ra trước khi app tắt
    }
}
