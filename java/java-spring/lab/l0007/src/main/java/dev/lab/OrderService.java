package dev.lab;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final String shopName;

    public OrderService(@Value("${shop.name}") String shopName) {
        this.shopName = shopName;
    }

    public void placeOrder(String customer) {
        System.out.println("Gửi tới " + customer + ": Cảm ơn bạn đã đặt hàng tại " + shopName + "!");
    }
}
