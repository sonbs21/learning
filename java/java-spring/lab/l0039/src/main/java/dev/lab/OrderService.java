package dev.lab;

import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final EmailService email;

    public OrderService(EmailService email) { this.email = email; }

    public void place(int orderId) {
        System.out.println("[" + Thread.currentThread().getName() + "] lưu đơn #" + orderId);
        email.sendConfirmation(orderId);
    }
}
