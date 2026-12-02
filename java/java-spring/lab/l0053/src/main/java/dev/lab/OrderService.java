package dev.lab;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class OrderService {

    @Autowired
    private MessageSender sender;   // field injection: kiểu hay gặp trong tutorial cũ

    public void placeOrder(String customer) {
        System.out.println("Đã tạo đơn hàng cho " + customer);
        sender.send(customer, "Cảm ơn bạn đã đặt hàng!");
    }
}
