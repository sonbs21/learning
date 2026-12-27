package dev.lab;

import jakarta.persistence.*;

@Entity
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private long price;

    protected Product() {}

    public Product(String name, long price) { this.name = name; this.price = price; }

    @Override
    public String toString() { return "Product{id=" + id + ", name=" + name + ", price=" + price + "}"; }
}
