package dev.lab;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class App implements CommandLineRunner {
    private final ProductRepository products;
    private final JdbcTemplate jdbc;

    public App(ProductRepository products, JdbcTemplate jdbc) { this.products = products; this.jdbc = jdbc; }

    @Override
    public void run(String... args) {
        if (products.count() == 0) {
            products.save(new Product("Áo thun", 150000));
            products.save(new Product("Quần jean", 450000));
        }
        // Hỏi thẳng database: bảng PRODUCT đang có những cột nào?
        System.out.println(">>> Cột của bảng: " + jdbc.queryForList(
                "select column_name from information_schema.columns where table_name = 'PRODUCT' order by ordinal_position",
                String.class));
        System.out.println(">>> Lịch sử migration: " + jdbc.queryForList(
                "select coalesce(\"version\", '-') || ' ' || \"description\" || ' (checksum ' || coalesce(cast(\"checksum\" as varchar), '-') || ')' from \"flyway_schema_history\" order by \"installed_rank\"", String.class));
        products.findAll().forEach(p -> System.out.println(">>> " + p));
    }
}
