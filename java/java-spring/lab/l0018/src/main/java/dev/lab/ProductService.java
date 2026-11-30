package dev.lab;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

// TẦNG NGHIỆP VỤ: luật của cửa hàng. So với bài 13 chỉ đổi đúng 1 dòng (save).
@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    public Product create(String name, long price) {
        // Luật cửa hàng: kiểm tra TRƯỚC khi lưu.
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Tên sản phẩm không được trống");
        }
        if (price <= 0) {
            throw new IllegalArgumentException("Giá phải lớn hơn 0");
        }
        return productRepository.save(new Product(name, price));   // chỉ đổi dòng này
    }
}
