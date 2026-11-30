import java.util.ArrayList;
import java.util.List;

// Cách viết "nhận từ bên ngoài" (Dependency Injection), chưa dùng Spring.
public class Sau {
    public static void main(String[] args) {
        System.out.println("--- 1. Lắp với email ---");
        OrderService a = new OrderService(new ConsoleEmailSender());
        a.placeOrder("an@example.com");

        System.out.println("--- 2. Lắp với SMS: OrderService không sửa dòng nào ---");
        OrderService b = new OrderService(new SmsSender());
        b.placeOrder("0901234567");

        System.out.println("--- 3. Lắp với bản giả để kiểm tra (test) ---");
        FakeSender fake = new FakeSender();
        OrderService c = new OrderService(fake);
        c.placeOrder("binh@example.com");
        System.out.println("Bản giả đã nhận " + fake.sent.size() + " tin: " + fake.sent);
    }
}

interface MessageSender {
    void send(String to, String message);
}

class ConsoleEmailSender implements MessageSender {
    public void send(String to, String message) {
        System.out.println("  [EMAIL] tới " + to + ": " + message);
    }
}

class SmsSender implements MessageSender {
    public void send(String to, String message) {
        System.out.println("  [SMS] tới " + to + ": " + message);
    }
}

class FakeSender implements MessageSender {
    final List<String> sent = new ArrayList<>(); // chỉ ghi lại, không gửi thật

    public void send(String to, String message) {
        sent.add(to);
    }
}

class OrderService {
    private final MessageSender sender;

    OrderService(MessageSender sender) {   // nhận từ bên ngoài
        this.sender = sender;
    }

    void placeOrder(String customer) {
        System.out.println("Đã tạo đơn hàng cho " + customer);
        sender.send(customer, "Cảm ơn bạn đã đặt hàng!");
    }
}
