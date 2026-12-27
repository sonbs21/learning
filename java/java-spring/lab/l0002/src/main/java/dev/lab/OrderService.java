package dev.lab;

import org.springframework.stereotype.Component;

@Component
public class OrderService {

    private final MessageSender sender;

    public OrderService(MessageSender sender) {
        System.out.println("(Spring đang gọi new OrderService(...), truyền vào: "
                + sender.getClass().getSimpleName() + ")");
        this.sender = sender;
    }

    public void placeOrder(String customer) {
        System.out.println("Đã tạo đơn hàng cho " + customer);
        sender.send(customer, "Cảm ơn bạn đã đặt hàng!");
    }
}
