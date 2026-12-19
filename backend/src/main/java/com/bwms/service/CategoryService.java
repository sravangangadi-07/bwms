package com.bwms.service;
import com.bwms.entity.ProductCategory;
import com.bwms.exception.GlobalExceptionHandler.ResourceNotFoundException;
import com.bwms.repository.CategoryRepository;
import java.util.List;
import org.springframework.stereotype.Service;
@Service
public class CategoryService {
  private final CategoryRepository repo;
  public CategoryService(CategoryRepository repo) { this.repo = repo; }
  public List<ProductCategory> list() { return repo.findAll(); }
  public ProductCategory create(ProductCategory c) { c.id = null; return repo.save(c); }
  public ProductCategory update(Long id, ProductCategory in) {
    ProductCategory c = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category not found"));
    c.name = in.name; return repo.save(c);
  }
  public void delete(Long id) { repo.deleteById(id); }
}
