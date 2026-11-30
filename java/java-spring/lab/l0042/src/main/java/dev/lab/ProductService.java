package dev.lab;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    // Dữ liệu mẫu nằm trong RAM cho gọn; bài này chỉ học về bảo mật.
    private final List<Product> products = new ArrayList<>(List.of(
            new Product(1L, "Áo thun", 150000),
            new Product(2L, "Quần jean", 450000)));
    private final AtomicLong nextId = new AtomicLong(3);

    public List<Product> findAll() {
        return products;
    }

    public Optional<Product> findById(Long id) {
        return products.stream().filter(p -> p.id().equals(id)).findFirst();
    }

    public Product create(String name, long price) {
        Product p = new Product(nextId.getAndIncrement(), name, price);
        products.add(p);
        return p;
    }

    public boolean delete(Long id) {
        return products.removeIf(p -> p.id().equals(id));
    }
}
