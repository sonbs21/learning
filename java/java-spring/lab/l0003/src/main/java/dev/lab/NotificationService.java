package dev.lab;

import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class NotificationService {

    private final List<MessageSender> senders;   // xin TẤT CẢ bean kiểu MessageSender

    public NotificationService(List<MessageSender> senders) {
        this.senders = senders;
    }

    public void broadcast(String to, String message) {
        System.out.println("Gửi khuyến mãi qua " + senders.size() + " kênh:");
        for (MessageSender sender : senders) {
            sender.send(to, message);
        }
    }
}
