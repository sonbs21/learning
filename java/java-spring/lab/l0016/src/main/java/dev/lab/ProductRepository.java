package dev.lab;

import org.springframework.data.jpa.repository.JpaRepository;

// Chỉ là một interface, KHÔNG có class cài đặt. Spring Data tự tạo ra lúc khởi động.
// JpaRepository<Product, Long>: quản lý entity Product, khoá chính kiểu Long.
public interface ProductRepository extends JpaRepository<Product, Long> {
}
