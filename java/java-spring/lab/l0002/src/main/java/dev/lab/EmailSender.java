package dev.lab;

import org.springframework.stereotype.Component;

@Component
public class EmailSender implements MessageSender {

    public EmailSender() {
        System.out.println("(Spring đang gọi new EmailSender())");
    }

    @Override
    public void send(String to, String message) {
        System.out.println("  [EMAIL] tới " + to + ": " + message);
    }
}
