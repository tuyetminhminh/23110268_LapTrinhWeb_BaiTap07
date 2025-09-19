// đặt ở package controllers/advice chẳng hạn
package vn.org.com.controllers.advice;

import org.springframework.web.bind.annotation.ModelAttribute;

import lombok.RequiredArgsConstructor;

@org.springframework.web.bind.annotation.ControllerAdvice
@RequiredArgsConstructor
public class NavbarAdvice {
  private final vn.org.com.service.CategoryService categoryService;

  @ModelAttribute("navCategories")
  public java.util.List<vn.org.com.entity.Category> navCategories(){
    return categoryService.findAll();
  }
}
