package dev.lab;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductRepository products;

    public ProductController(ProductRepository products) {
        this.products = products;
    }

    // Trả về TẤT CẢ sản phẩm. 23 thì được, 100.000 thì sao?
    @GetMapping
    public List<Product> findAll() {
        return products.findAll();
    }
}
