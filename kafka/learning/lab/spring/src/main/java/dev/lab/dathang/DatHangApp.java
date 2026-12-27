package dev.lab.dathang;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Bài 12: service đặt hàng (REST, cổng 8080) ghi event vào topic don-hang. */
@SpringBootApplication
public class DatHangApp {
    public static void main(String[] args) {
        SpringApplication.run(DatHangApp.class, args);
    }
}
