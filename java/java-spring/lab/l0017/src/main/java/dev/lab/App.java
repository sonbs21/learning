package dev.lab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class App {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(App.class, args);
        ProductRepository repo = context.getBean(ProductRepository.class);

        repo.save(new Product("Áo thun", 150000));
        repo.save(new Product("Quần jean", 450000));
        repo.save(new Product("Mũ lưỡi trai", 90000));
        repo.save(new Product("Giày thể thao", 900000));

        System.out.println("--- 1. Giá <= 200000");
        repo.findByPriceLessThanEqual(200000).forEach(System.out::println);

        System.out.println("--- 2. Tên chứa 'JEAN'");
        repo.findByNameContainingIgnoreCase("JEAN").forEach(System.out::println);

        System.out.println("--- 3. Đếm sản phẩm giá > 400000");
        System.out.println(repo.countByPriceGreaterThan(400000));

        System.out.println("--- 4. Đã có 'Áo thun' chưa? Có 'Áo khoác' chưa?");
        System.out.println(repo.existsByName("Áo thun") + " / " + repo.existsByName("Áo khoác"));

        context.close();
    }
}
