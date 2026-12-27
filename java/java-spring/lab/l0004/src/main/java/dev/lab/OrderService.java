package dev.lab;

import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final MessageSender sender;
    private final Clock clock;

    public OrderService(MessageSender sender, Clock clock) {
        this.sender = sender;
        this.clock = clock;
    }

    public void placeOrder(String customer) {
        System.out.println("Đã tạo đơn hàng cho " + customer + " lúc " + LocalDateTime.now(clock));
        sender.send(customer, "Cảm ơn bạn đã đặt hàng!");
    }
}
