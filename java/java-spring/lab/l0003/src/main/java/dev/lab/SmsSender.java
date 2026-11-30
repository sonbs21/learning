package dev.lab;

import org.springframework.stereotype.Component;

@Component
public class SmsSender implements MessageSender {

    @Override
    public void send(String to, String message) {
        System.out.println("  [SMS] tới " + to + ": " + message);
    }
}
