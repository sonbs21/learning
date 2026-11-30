package dev.lab;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Tìm theo tên, không phân biệt hoa thường: "áo" khớp "Áo thun"
    List<Product> findByNameContainingIgnoreCase(String keyword);

    // Sản phẩm sắp hết hàng: tồn kho dưới ngưỡng, ít nhất đứng trước
    @Query("select p from Product p where p.stock < :min order by p.stock")
    List<Product> lowStock(int min);
}
