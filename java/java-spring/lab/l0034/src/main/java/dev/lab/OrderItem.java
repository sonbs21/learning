package dev.lab;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

// Một dòng trong đơn hàng: sản phẩm nào, bao nhiêu cái.
@Entity
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private Order order;        // dòng này thuộc đơn nào → cột order_id
    @ManyToOne
    private Product product;
    private int quantity;

    protected OrderItem() {
    }

    OrderItem(Order order, Product product, int quantity) {
        this.order = order;
        this.product = product;
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return quantity + " x " + product.getName();
    }
}
