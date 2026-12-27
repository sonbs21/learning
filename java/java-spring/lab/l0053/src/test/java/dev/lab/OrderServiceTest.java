package dev.lab;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class OrderServiceTest {

    @Test
    void dat_hang_thi_gui_loi_cam_on() {
        List<String> sent = new ArrayList<>();
        MessageSender fake = (to, message) -> sent.add(to + ": " + message);   // bản giả, không gửi email thật

        OrderService service = new OrderService();
        // Làm sao đưa "fake" vào service? Field private, không có constructor nhận nó...
        service.placeOrder("an@example.com");

        assertThat(sent).containsExactly("an@example.com: Cảm ơn bạn đã đặt hàng!");
    }
}
