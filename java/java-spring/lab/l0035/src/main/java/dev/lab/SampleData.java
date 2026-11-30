package dev.lab;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

// Nạp 23 sản phẩm mẫu: "Sản phẩm 1" giá 10000, "Sản phẩm 2" giá 20000, ...
@Component
public class SampleData {

    private final ProductRepository products;

    public SampleData(ProductRepository products) {
        this.products = products;
    }

    @PostConstruct
    void load() {
        for (int i = 1; i <= 23; i++) {
            products.save(new Product("Sản phẩm " + i, i * 10000L));
        }
    }
}
