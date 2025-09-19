package vn.org.com.controllers.admin;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import vn.org.com.entity.Category;
import vn.org.com.models.CategoryModel;
import vn.org.com.service.CategoryService;

@Controller
@RequestMapping("/admin/categories")
@RequiredArgsConstructor
public class CategoryController {

	private final CategoryService categoryService;

	// Cho phép các size hợp lệ (chọn trong UI)
	private static final List<Integer> ALLOWED_SIZES = List.of(5, 10, 15, 25, 50, 100);

	private int normalizeSize(Integer size) {
		int def = 10;
		if (size == null)
			return def;
		return ALLOWED_SIZES.contains(size) ? size : def;
	}

	// ============ LIST (mặc định) ============
	@GetMapping("")
	public String list(@RequestParam(value = "page", defaultValue = "1") int page,
			@RequestParam(value = "size", required = false) Integer size,
			@RequestParam(value = "name", required = false) String name) {
		// chuyển sang searchpaginated và giữ tham số hiện có
		return "redirect:/admin/categories/searchpaginated?page=" + page + "&size=" + normalizeSize(size)
				+ (StringUtils.hasText(name) ? "&name=" + name : "");
	}

	@GetMapping("/searchpaginated")
	public String search(Model model, @RequestParam(name = "name", required = false) String name,
			@RequestParam(name = "page", defaultValue = "1") int page,
			@RequestParam(name = "size", required = false) Integer sizeParam) {

		int size = normalizeSize(sizeParam);

		Page<Category> categoryPage = StringUtils.hasText(name)
				? categoryService.search(name, PageRequest.of(page - 1, size))
				: categoryService.findAll(PageRequest.of(page - 1, size));

		int totalPages = Math.max(1, categoryPage.getTotalPages()); // luôn ≥ 1 để còn render pagination
		int current = categoryPage.getNumber() + 1;

		List<Integer> pageNumbers = IntStream.rangeClosed(Math.max(1, current - 2), Math.min(current + 2, totalPages))
				.boxed().toList();

		model.addAttribute("categoryPage", categoryPage);
		model.addAttribute("pageNumbers", pageNumbers);
		model.addAttribute("name", name);
		model.addAttribute("size", size);
		model.addAttribute("current", current);
		model.addAttribute("totalPages", totalPages);
		return "admin/categories/list";
	}

	// ============ ADD ============
	@GetMapping("/add")
	public String add(Model model, @RequestParam(value = "page", defaultValue = "1") int page,
			@RequestParam(value = "size", required = false) Integer size,
			@RequestParam(value = "name", required = false) String name) {
		CategoryModel form = new CategoryModel();
		form.setIsEdit(false);
		model.addAttribute("category", form); // trùng th:object

		// giữ tham số để quay lại list đúng vị trí
		model.addAttribute("page", page);
		model.addAttribute("size", normalizeSize(size));
		model.addAttribute("name", name);
		return "admin/categories/addOrEdit";
	}

	// ============ EDIT ============
	@GetMapping("/edit/{id}")
	public String edit(@PathVariable("id") Long id, Model model, RedirectAttributes ra,
			@RequestParam(value = "page", defaultValue = "1") int page,
			@RequestParam(value = "size", required = false) Integer size,
			@RequestParam(value = "name", required = false) String name) {
		Optional<Category> opt = categoryService.findById(id);
		if (opt.isEmpty()) {
			ra.addFlashAttribute("message", "Không tìm thấy thể loại id=" + id);
			ra.addAttribute("page", page);
			ra.addAttribute("size", normalizeSize(size));
			if (StringUtils.hasText(name))
				ra.addAttribute("name", name);
			return "redirect:/admin/categories/searchpaginated";
		}
		CategoryModel form = new CategoryModel();
		BeanUtils.copyProperties(opt.get(), form);
		form.setIsEdit(true);
		model.addAttribute("category", form); // trùng th:object

		// giữ tham số
		model.addAttribute("page", page);
		model.addAttribute("size", normalizeSize(size));
		model.addAttribute("name", name);
		return "admin/categories/addOrEdit";
	}

	// ============ DELETE ============
	@GetMapping("/delete/{id}")
	public String delete(@PathVariable("id") Long id, RedirectAttributes ra,
			@RequestParam(value = "page", defaultValue = "1") int page,
			@RequestParam(value = "size", required = false) Integer size,
			@RequestParam(value = "name", required = false) String name) {
		try {
			categoryService.deleteById(id);
			ra.addFlashAttribute("message", "Xóa thể loại thành công!");
		} catch (DataIntegrityViolationException ex) {
			ra.addFlashAttribute("message", "Không thể xóa: Thể loại đang được tham chiếu!");
		}
		// quay về đúng trang/size/name
		ra.addAttribute("page", page);
		ra.addAttribute("size", normalizeSize(size));
		if (StringUtils.hasText(name))
			ra.addAttribute("name", name);
		return "redirect:/admin/categories/searchpaginated";
	}

	// ============ SAVE OR UPDATE ============
	@PostMapping("/saveOrUpdate")
	public String saveOrUpdate(@Valid @ModelAttribute("category") CategoryModel form, BindingResult result,
			RedirectAttributes ra, Model model, @RequestParam(value = "page", defaultValue = "1") int page,
			@RequestParam(value = "size", required = false) Integer size,
			@RequestParam(value = "name", required = false) String name) {

		// validate cơ bản
		if (result.hasErrors()) {
			// trả lại form + giữ tham số
			model.addAttribute("page", page);
			model.addAttribute("size", normalizeSize(size));
			model.addAttribute("name", name);
			return "admin/categories/addOrEdit";
		}

		// chống trùng tên (không phân biệt hoa thường)
		Long excludeId = (form.getCategoryId() != null ? form.getCategoryId() : null);
		if (categoryService.nameExists(form.getCategoryName(), excludeId)) {
			result.rejectValue("categoryName", "category.name.duplicate", "Tên thể loại đã tồn tại");
			model.addAttribute("page", page);
			model.addAttribute("size", normalizeSize(size));
			model.addAttribute("name", name);
			return "admin/categories/addOrEdit";
		}

		// Map dữ liệu sang entity
		Category entity = (form.getCategoryId() != null)
				? categoryService.findById(form.getCategoryId()).orElse(new Category())
				: new Category();
		entity.setCategoryName(form.getCategoryName());

		categoryService.save(entity);

		ra.addFlashAttribute("message",
				(form.getCategoryId() != null) ? "Cập nhật thể loại thành công!" : "Thêm mới thể loại thành công!");

		// quay về đúng trang/size/name
		ra.addAttribute("page", page);
		ra.addAttribute("size", normalizeSize(size));
		if (StringUtils.hasText(name))
			ra.addAttribute("name", name);
		return "redirect:/admin/categories/searchpaginated";
	}

	// ============ (tuỳ dùng) Helper cũ ============
	private void populateList(Model model, String name, int page, int size) {
		Page<Category> categoryPage = StringUtils.hasText(name)
				? categoryService.search(name.trim(), PageRequest.of(Math.max(0, page - 1), size))
				: categoryService.findAll(PageRequest.of(Math.max(0, page - 1), size));

		int total = categoryPage.getTotalPages();
		List<Integer> pageNumbers = (total > 0)
				? IntStream.rangeClosed(Math.max(1, page - 2), Math.min(page + 2, total)).boxed().toList()
				: List.of();

		model.addAttribute("categoryPage", categoryPage);
		model.addAttribute("pageNumbers", pageNumbers);
		model.addAttribute("name", name);
	}
}
