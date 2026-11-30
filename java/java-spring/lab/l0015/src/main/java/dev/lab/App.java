package dev.lab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class App {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(App.class, args);
        ProductRepository repo = context.getBean(ProductRepository.class);

        System.out.println("--- 1. Lưu 2 sản phẩm");
        Product ao = repo.save(new Product("Áo thun", 150000));
        repo.save(new Product("Quần jean", 450000));
        System.out.println("Vừa lưu: " + ao);

        System.out.println("--- 2. Đọc tất cả");
        System.out.println(repo.findAll());

        System.out.println("--- 3. Tìm theo id");
        System.out.println(repo.findById(2L));
        System.out.println(repo.findById(99L));

        System.out.println("--- 4. Đếm");
        System.out.println(repo.count());

        context.close();
    }
}
