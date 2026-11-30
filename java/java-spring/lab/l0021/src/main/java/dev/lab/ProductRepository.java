package dev.lab;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

// TẦNG LƯU TRỮ: chỉ biết cất và lấy dữ liệu. Không biết luật cửa hàng, không biết HTTP.
// Phần sau: lớp này sẽ được thay bằng database, hai tầng kia không phải sửa.
@Repository
public class ProductRepository {

    private final Map<Long, Product> products = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public Product save(String name, long price) {
        Product product = new Product(nextId.getAndIncrement(), name, price);
        products.put(product.id(), product);
        return product;
    }

    public List<Product> findAll() {
        return List.copyOf(products.values());
    }

    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(products.get(id));
    }
}
