package com.bwms.controller;
import com.bwms.entity.ProductCategory;
import com.bwms.service.CategoryService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/categories")
public class CategoryController {
  private final CategoryService s;
  public CategoryController(CategoryService s) { this.s = s; }
  @GetMapping public List<ProductCategory> list() { return s.list(); }
  @PostMapping @ResponseStatus(HttpStatus.CREATED) public ProductCategory create(@Valid @RequestBody ProductCategory c) { return s.create(c); }
  @PutMapping("/{id}") public ProductCategory update(@PathVariable Long id, @Valid @RequestBody ProductCategory c) { return s.update(id, c); }
  @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { s.delete(id); }
}
