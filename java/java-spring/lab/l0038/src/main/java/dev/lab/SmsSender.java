package dev.lab;

import org.springframework.stereotype.Component;

// Dùng khi chạy thật: gửi SMS (ở đây giả lập bằng một dòng in).
@Component
public class SmsSender implements MessageSender {
    @Override
    public void send(String message) {
        System.out.println("[SMS → 0900-000-000] " + message);
    }
}
