package vn.org.com.controllers.admin;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import vn.org.com.entity.Category;
import vn.org.com.entity.Product;
import vn.org.com.repository.CategoryRepository;
import vn.org.com.service.ProductService;

import java.util.List;

@Controller
@RequestMapping("admin/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final CategoryRepository categoryRepository; // hoặc CategoryService nếu bạn đã có

    /* ======= Helpers ======= */
    private void loadCategories(Model model) {
        List<Category> categories = categoryRepository.findAll();
        model.addAttribute("categories", categories);
    }

    /* ======= List + search + filter + paging ======= */
    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) Long categoryId,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "5") int size,
                       Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("productId").descending());
        Page<Product> pageData = productService.findAll(q, categoryId, pageable);

        model.addAttribute("pageData", pageData);
        model.addAttribute("q", q);
        model.addAttribute("categoryId", categoryId);
        loadCategories(model);
        return "admin/products/list"; // templates/products/list.html
    }

    /* ======= Create ======= */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("product", new Product());
        loadCategories(model);
        return "products/form"; // templates/products/form.html
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("product") Product product,
                         BindingResult br,
                         @RequestParam("categoryId") Long categoryId,
                         Model model) {
        if (br.hasErrors()) {
            loadCategories(model);
            return "admin/products/form";
        }
        // Gán Category theo id (an toàn hơn là trông chờ binding nested)
        Category cate = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + categoryId));
        product.setCategory(cate);

        productService.save(product);
        return "redirect:/admin/products";
    }

    /* ======= Edit ======= */
    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        Product p = productService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
        model.addAttribute("product", p);
        model.addAttribute("categoryId", p.getCategory() != null ? p.getCategory().getCategoryId() : null);
        loadCategories(model);
        return "admin/products/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("product") Product product,
                         BindingResult br,
                         @RequestParam("categoryId") Long categoryId,
                         Model model) {
        if (br.hasErrors()) {
            loadCategories(model);
            return "admin/products/form";
        }
        // giữ id
        product.setProductId(id);

        Category cate = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + categoryId));
        product.setCategory(cate);

        productService.save(product);
        return "redirect:/admin/products";
    }

    /* ======= Delete ======= */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        productService.deleteById(id);
        return "redirect:/admin/products";
    }
}
