package vn.org.com.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.org.com.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Tìm theo tên (không phân biệt hoa thường)
    Page<Product> findByProductNameContainingIgnoreCase(String keyword, Pageable pageable);

    // Lọc theo categoryId
    Page<Product> findByCategory_CategoryId(Long categoryId, Pageable pageable);

    // Kết hợp tên + category (nếu muốn tách thì xử lý ở service)
    Page<Product> findByProductNameContainingIgnoreCaseAndCategory_CategoryId(
            String keyword, Long categoryId, Pageable pageable
    );
}
