package dev.lab;

import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Primary;

@Primary
@Component
public class EmailSender implements MessageSender {

    @Override
    public void send(String to, String message) {
        System.out.println("  [EMAIL] tới " + to + ": " + message);
    }
}
