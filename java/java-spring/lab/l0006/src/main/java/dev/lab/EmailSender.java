package dev.lab;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

@Component
public class EmailSender implements MessageSender {

    public EmailSender() {
        System.out.println("[A] constructor: tạo object EmailSender");
    }

    @PostConstruct
    public void connect() {
        System.out.println("[B] @PostConstruct: mở kết nối tới mail server");
    }

    @Override
    public void send(String to, String message) {
        System.out.println("    [EMAIL] tới " + to + ": " + message);
    }

    @PreDestroy
    public void disconnect() {
        System.out.println("[C] @PreDestroy: đóng kết nối mail server");
    }
}
