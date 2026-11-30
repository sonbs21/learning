package dev.lab;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

// Ràng buộc đặt ngay trên dữ liệu client gửi lên.
// Lưu ý: chỉ gắn annotation thôi thì CHƯA có gì xảy ra (bước 1 của bài 20).
public record NewProduct(
        @NotBlank(message = "Tên sản phẩm không được trống") String name,
        @Positive(message = "Giá phải lớn hơn 0") long price) {
}
