package dev.lab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class App {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(App.class, args);
        ProductRepository repo = context.getBean(ProductRepository.class);

        System.out.println(">>> Lúc khởi động có " + repo.count() + " sản phẩm");

        // Mỗi lần chạy thêm 1 sản phẩm, để xem dữ liệu có cộng dồn qua các lần chạy không.
        Product moi = repo.save(new Product("Mũ lần chạy " + (repo.count() + 1), 90000));
        System.out.println(">>> Vừa thêm: " + moi);
        System.out.println(">>> Giờ có " + repo.count() + " sản phẩm");

        context.close();
    }
}
