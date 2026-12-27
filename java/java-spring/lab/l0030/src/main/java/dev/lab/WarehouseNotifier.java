package dev.lab;

import org.springframework.stereotype.Component;

// Báo cho kho biết cần soạn hàng. Có thể "hỏng" để giả lập sự cố mạng.
@Component
public class WarehouseNotifier {

    private boolean broken = false;

    public void setBroken(boolean broken) {
        this.broken = broken;
    }

    public void notifyWarehouse(String message) {
        if (broken) {
            throw new IllegalStateException("Không gửi được thông báo cho kho");
        }
        System.out.println("[KHO] " + message);
    }
}
