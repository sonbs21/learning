package dev.lab;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class App implements CommandLineRunner {
    private final ProductRepository products;

    public App(ProductRepository products) { this.products = products; }

    @Override
    public void run(String... args) {
        if (products.count() == 0) {
            products.save(new Product("Áo thun", 150000, 10));
            products.save(new Product("Quần jean", 450000, 2));
            products.save(new Product("Mũ lưỡi trai", 90000, 0));
        }
        System.out.println(">>> Tìm 'áo': " + products.findByNameContainingIgnoreCase("áo"));
        System.out.println(">>> Sắp hết (< 5): " + products.lowStock(5));
    }
}
