package dev.lab;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ProductServiceTest {

    @Test
    void createGivesFirstProductId1() {
        ProductService service = new ProductService(new ProductRepository());

        Product product = service.create("Áo thun", 150000);

        assertThat(product.id()).isEqualTo(1L);
    }
}
