// Cách viết "tự new": OrderService tự tạo thứ nó cần.
public class Truoc {
    public static void main(String[] args) {
        OrderService orderService = new OrderService();
        orderService.placeOrder("an@example.com");
    }
}

class ConsoleEmailSender {
    void send(String to, String message) {
        System.out.println("  [EMAIL] tới " + to + ": " + message);
    }
}

class OrderService {
    private final ConsoleEmailSender emailSender = new ConsoleEmailSender(); // tự new

    void placeOrder(String customer) {
        System.out.println("Đã tạo đơn hàng cho " + customer);
        emailSender.send(customer, "Cảm ơn bạn đã đặt hàng!");
    }
}
