package vn.org.com.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.org.com.entity.Product;
import vn.org.com.repository.ProductRepository;
import vn.org.com.service.ProductService;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository repo;

    @Override
    public Page<Product> findAll(String keyword, Long categoryId, Pageable pageable) {
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        boolean hasCate    = categoryId != null;

        if (hasKeyword && hasCate) {
            return repo.findByProductNameContainingIgnoreCaseAndCategory_CategoryId(
                    keyword.trim(), categoryId, pageable
            );
        } else if (hasKeyword) {
            return repo.findByProductNameContainingIgnoreCase(keyword.trim(), pageable);
        } else if (hasCate) {
            return repo.findByCategory_CategoryId(categoryId, pageable);
        }
        return repo.findAll(pageable);
    }

    @Override
    public Optional<Product> findById(Long id) {
        return repo.findById(id);
    }

    @Override
    public Product save(Product p) {
        return repo.save(p);
    }

    @Override
    public void deleteById(Long id) {
        repo.deleteById(id);
    }
}
