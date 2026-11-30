package dev.lab;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private final Map<Long, Product> products = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    // Dữ liệu mẫu để có cái mà lọc.
    public ProductService() {
        create("Áo thun", 150000);
        create("Quần jean", 450000);
        create("Mũ lưỡi trai", 90000);
        create("Giày thể thao", 900000);
    }

    public List<Product> findAll() {
        return List.copyOf(products.values());
    }

    // Sản phẩm có giá <= maxPrice
    public List<Product> findByMaxPrice(long maxPrice) {
        return products.values().stream()
                .filter(p -> p.price() <= maxPrice)
                .toList();
    }

    // Sản phẩm có tên chứa từ khoá (không phân biệt hoa thường)
    public List<Product> search(String keyword) {
        String k = keyword.toLowerCase();
        return products.values().stream()
                .filter(p -> p.name().toLowerCase().contains(k))
                .toList();
    }

    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(products.get(id));
    }

    public Product create(String name, long price) {
        Product product = new Product(nextId.getAndIncrement(), name, price);
        products.put(product.id(), product);
        return product;
    }
}
