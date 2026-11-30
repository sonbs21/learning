package dev.lab;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

// @Entity: mỗi object Product = một dòng trong bảng "product".
@Entity
public class Product {

    @Id                                                   // khoá chính
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // database tự cấp số 1, 2, 3...
    private Long id;

    private String name;   // cột "name"
    private long price;    // cột "price"

    // JPA cần constructor không tham số để tự tạo object khi đọc từ database.
    protected Product() {
    }

    public Product(String name, long price) {
        this.name = name;
        this.price = price;
    }

    public void rename(String newName) { this.name = newName; }

    public Long getId() { return id; }
    public String getName() { return name; }
    public long getPrice() { return price; }

    @Override
    public String toString() {
        return "Product[id=" + id + ", name=" + name + ", price=" + price + "]";
    }
}
