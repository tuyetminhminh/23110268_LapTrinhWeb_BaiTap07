package vn.org.com.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.org.com.entity.Product;

import java.util.Optional;

public interface ProductService {
    Page<Product> findAll(String keyword, Long categoryId, Pageable pageable);
    Optional<Product> findById(Long id);
    Product save(Product p);
    void deleteById(Long id);
}
