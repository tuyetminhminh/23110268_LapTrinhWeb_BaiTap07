package vn.org.com.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import vn.org.com.entity.Category;


public interface CategoryService {
	Category save(Category entity);
    List<Category> findAll();
    Page<Category> findAll(Pageable pageable);
    Optional<Category> findById(Long id);
    void deleteById(Long id);

    // search
    Page<Category> search(String name, Pageable pageable);
    List<Category> search(String name);
    
    boolean nameExists(String name, Long excludeId);
}
