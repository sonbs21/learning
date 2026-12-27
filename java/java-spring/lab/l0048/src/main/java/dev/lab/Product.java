package dev.lab;

import jakarta.persistence.*;

@Entity
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private long unitPrice;
    private int stock;

    protected Product() {}

    public Product(String name, long unitPrice, int stock) { this.name = name; this.unitPrice = unitPrice; this.stock = stock; }

    public Long getId() { return id; }
    public String getName() { return name; }
    public long getUnitPrice() { return unitPrice; }
    public int getStock() { return stock; }

    @Override
    public String toString() { return "Product{id=" + id + ", name=" + name + ", unitPrice=" + unitPrice + ", stock=" + stock + "}"; }
}
