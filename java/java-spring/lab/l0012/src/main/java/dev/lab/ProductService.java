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

    public ProductService() {
        create("Áo thun", 150000);
        create("Quần jean", 450000);
    }

    public List<Product> findAll() {
        return List.copyOf(products.values());
    }

    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(products.get(id));
    }

    public Product create(String name, long price) {
        Product product = new Product(nextId.getAndIncrement(), name, price);
        products.put(product.id(), product);
        return product;
    }

    // Thay sản phẩm cũ bằng bản mới (giữ nguyên id). Không có id đó -> Optional rỗng.
    // computeIfPresent: "nếu có key này thì thay giá trị", làm trong một bước nên an toàn đa luồng.
    public Optional<Product> update(Long id, String name, long price) {
        Product updated = products.computeIfPresent(id, (key, old) -> new Product(id, name, price));
        return Optional.ofNullable(updated);
    }

    // true nếu đã xoá, false nếu không có sản phẩm đó.
    public boolean delete(Long id) {
        return products.remove(id) != null;
    }
}
