package dev.lab;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    // Dữ liệu mẫu nằm trong RAM. Chưa có database (sẽ học sau).
    private final List<Product> products = List.of(
            new Product(1L, "Áo thun", 150000),
            new Product(2L, "Quần jean", 450000));

    public List<Product> findAll() {
        return products;
    }

    public Optional<Product> findById(Long id) {
        return products.stream().filter(p -> p.id().equals(id)).findFirst();
    }
}
