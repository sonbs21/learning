package dev.lab;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ShoppingCart {

    private final List<String> items = new ArrayList<>();

    public ShoppingCart() {
        System.out.println("(Spring gọi new ShoppingCart())");
    }

    public void add(String item) {
        items.add(item);
    }

    public List<String> getItems() {
        return items;
    }
}
