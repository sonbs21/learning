package dev.lab;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final String shopName;
    private final String hotline;

    public OrderService(@Value("${shop.name}") String shopName,
                        @Value("${shop.hotline}") String hotline) {
        this.shopName = shopName;
        this.hotline = hotline;
    }

    public void placeOrder(String customer) {
        System.out.println("Gửi tới " + customer + ": Cảm ơn bạn đã đặt hàng tại "
                + shopName + "! Hotline: " + hotline);
    }
}
