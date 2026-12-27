package dev.lab;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class App implements CommandLineRunner {
    private final ProductService products;

    public App(ProductService products) { this.products = products; }

    @Override
    public void run(String... args) {
        long start = System.currentTimeMillis();
        for (int i = 1; i <= 3; i++) {
            System.out.println("Lần " + i + ": sp 1 giá " + products.priceOf(1));
        }
        System.out.println("sp 2 giá " + products.priceOf(2));
        System.out.println(">>> Tổng thời gian: " + (System.currentTimeMillis() - start) + " ms");

        products.updatePrice(1, 90_000);
        System.out.println("Sau khi giảm giá: sp 1 giá " + products.priceOf(1));
    }
}
