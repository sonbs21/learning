package dev.lab;

import org.springframework.data.jpa.repository.JpaRepository;

// TẦNG LƯU TRỮ, phiên bản database. So với bài 13: hết map, hết AtomicLong, hết code.
public interface ProductRepository extends JpaRepository<Product, Long> {
}
