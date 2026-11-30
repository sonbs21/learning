package dev.lab;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "orders")   // "order" là từ khoá SQL (Mốc 2)
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nhiều đơn hàng -> một sản phẩm. Trong bảng: cột product_id trỏ tới product.id
    @ManyToOne
    private Product product;

    private int quantity;

    protected Order() {
    }

    public Order(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }

    @Override
    public String toString() {
        return "Order[id=" + id + ", " + quantity + " x " + product.getName() + "]";
    }
}
