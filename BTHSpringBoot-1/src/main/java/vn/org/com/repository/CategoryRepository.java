package vn.org.com.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.org.com.entity.Category;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

	boolean existsByCategoryNameIgnoreCase(String categoryName);

	boolean existsByCategoryNameIgnoreCaseAndCategoryIdNot(String categoryName, Long categoryId);

	Page<Category> findByCategoryNameContainingIgnoreCase(String name, Pageable pageable);

	List<Category> findByCategoryNameContainingIgnoreCase(String name);
}
