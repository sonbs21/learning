package dev.lab;

import org.springframework.stereotype.Component;

// Dùng khi phát triển: chỉ in ra màn hình.
@Component
public class ConsoleSender implements MessageSender {
    @Override
    public void send(String message) {
        System.out.println("[CONSOLE] " + message);
    }
}
