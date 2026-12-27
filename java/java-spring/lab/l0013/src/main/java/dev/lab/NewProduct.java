package dev.lab;

// Dữ liệu client gửi lên khi tạo sản phẩm: không có id, vì id do server cấp.
public record NewProduct(String name, long price) {
}
