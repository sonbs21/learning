package dev.lab;

import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class ProductService {
    // Giả lập bảng products trong database
    private final Map<Long, Integer> db = new HashMap<>(Map.of(1L, 100_000, 2L, 250_000));

    // Giả lập một câu SELECT chậm: mất 1 giây
    public int priceOf(long id) {
        System.out.println("  (tra DB giá sản phẩm " + id + "...)");
        try { Thread.sleep(1000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        return db.get(id);
    }

    public void updatePrice(long id, int newPrice) {
        db.put(id, newPrice);
        System.out.println("  (đã cập nhật giá sản phẩm " + id + " = " + newPrice + ")");
    }
}
