package dev.lab;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private int stock;   // số lượng còn trong kho

    protected Product() {
    }

    public Product(String name, int stock) {
        this.name = name;
        this.stock = stock;
    }

    // Trừ kho. Không đủ hàng thì từ chối.
    public void take(int quantity) {
        if (quantity > stock) {
            throw new IllegalStateException("Không đủ hàng: còn " + stock);
        }
        stock -= quantity;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public int getStock() { return stock; }
}
