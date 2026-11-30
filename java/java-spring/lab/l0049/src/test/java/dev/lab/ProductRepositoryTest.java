package dev.lab;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class ProductRepositoryTest {

    @Autowired ProductRepository products;

    @Test
    void database_trong_khi_bat_dau() {
        assertThat(products.count()).isEqualTo(0);
    }

    @Test
    void tim_theo_ten_khong_phan_biet_hoa_thuong() {
        products.save(new Product("Áo thun", 150000, 10));
        products.save(new Product("Quần jean", 450000, 2));
        assertThat(products.findByNameContainingIgnoreCase("ÁO"))
                .extracting(Product::getName).containsExactly("Áo thun");
    }

    @Test
    void sap_het_hang_xep_it_nhat_truoc() {
        products.save(new Product("Áo thun", 150000, 10));
        products.save(new Product("Quần jean", 450000, 2));
        products.save(new Product("Mũ lưỡi trai", 90000, 0));
        assertThat(products.lowStock(5))
                .extracting(Product::getName).containsExactly("Mũ lưỡi trai", "Quần jean");
    }
}
