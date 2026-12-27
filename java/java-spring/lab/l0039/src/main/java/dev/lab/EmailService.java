package dev.lab;

import org.springframework.stereotype.Service;

@Service
public class EmailService {

    // Giả lập gửi email chậm: mất 2 giây
    public void sendConfirmation(int orderId) {
        String t = Thread.currentThread().getName();
        System.out.println("  [" + t + "] bắt đầu gửi email đơn #" + orderId);
        try { Thread.sleep(2000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        System.out.println("  [" + t + "] đã gửi xong email đơn #" + orderId);
    }
}
