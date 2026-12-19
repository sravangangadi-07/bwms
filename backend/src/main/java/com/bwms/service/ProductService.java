package com.bwms.service;
import com.bwms.dto.ProductDtos.*;
import com.bwms.entity.Product;
import com.bwms.exception.GlobalExceptionHandler.ResourceNotFoundException;
import com.bwms.repository.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class ProductService {
  private final ProductRepository repo; private final CategoryRepository cats;
  public ProductService(ProductRepository repo, CategoryRepository cats) { this.repo = repo; this.cats = cats; }
  private ProductRes toDto(Product p) {
    return new ProductRes(p.id, p.name, p.category == null ? null : p.category.id,
        p.category == null ? null : p.category.name, p.unit, p.active);
  }
  @Transactional(readOnly = true)
  public Page<ProductRes> list(String q, int page, int size) {
    return repo.findByNameContainingIgnoreCase(q, PageRequest.of(page, size, Sort.by("name"))).map(this::toDto);
  }
  private ProductRes save(Product p, ProductReq r) {
    p.name = r.name(); p.unit = r.unit(); p.active = r.active() == null || r.active();
    p.category = cats.findById(r.categoryId()).orElseThrow(() -> new ResourceNotFoundException("Category not found"));
    return toDto(repo.save(p));
  }
  @Transactional public ProductRes create(ProductReq r) { return save(new Product(), r); }
  @Transactional public ProductRes update(Long id, ProductReq r) {
    return save(repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product not found")), r);
  }
  public void delete(Long id) { repo.deleteById(id); }
}
