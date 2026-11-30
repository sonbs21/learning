package dev.lab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class App {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(App.class, args);

        // Dùng service KHÔNG qua HTTP: nạp dữ liệu mẫu ngay trong main.
        ProductService service = context.getBean(ProductService.class);
        service.create("Áo thun", 150000);
        service.create("Quần jean", 450000);
        try {
            service.create("Áo lỗi", -1);
        } catch (IllegalArgumentException e) {
            System.out.println(">>> Không tạo được: " + e.getMessage());
        }
        System.out.println(">>> Đã nạp " + service.findAll().size() + " sản phẩm mẫu");
    }
}
