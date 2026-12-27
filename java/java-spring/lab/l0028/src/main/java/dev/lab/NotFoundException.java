package dev.lab;

// Exception của RIÊNG cửa hàng: "không tìm thấy thứ bạn hỏi".
// extends RuntimeException nên không bắt buộc phải khai báo throws.
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
