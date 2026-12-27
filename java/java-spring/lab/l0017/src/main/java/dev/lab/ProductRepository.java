package dev.lab;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Spring Data đọc TÊN method rồi tự viết câu SQL. Không cần viết thân method.

    // ... where price <= ?
    List<Product> findByPriceLessThanEqual(long maxPrice);

    // ... where upper(name) like upper('%' || ? || '%')
    List<Product> findByNameContainingIgnoreCase(String keyword);

    // select count(*) ... where price > ?   -> trả về số
    long countByPriceGreaterThan(long price);

    // có sản phẩm tên này chưa? -> true/false
    boolean existsByName(String name);
}
