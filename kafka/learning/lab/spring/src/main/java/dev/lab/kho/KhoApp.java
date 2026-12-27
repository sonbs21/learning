package dev.lab.kho;

import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

/** Bài 13: service kho, chỉ đọc event (không mở cổng web). */
@SpringBootApplication
public class KhoApp {
    public static void main(String[] args) {
        new SpringApplicationBuilder(KhoApp.class).web(WebApplicationType.NONE).run(args);
    }
}
