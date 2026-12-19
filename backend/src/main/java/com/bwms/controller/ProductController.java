package com.bwms.controller;
import com.bwms.dto.ProductDtos.*;
import com.bwms.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/products")
public class ProductController {
  private final ProductService s;
  public ProductController(ProductService s) { this.s = s; }
  @GetMapping public Page<ProductRes> list(@RequestParam(defaultValue = "") String search, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) { return s.list(search, page, size); }
  @PostMapping @ResponseStatus(HttpStatus.CREATED) public ProductRes create(@Valid @RequestBody ProductReq r) { return s.create(r); }
  @PutMapping("/{id}") public ProductRes update(@PathVariable Long id, @Valid @RequestBody ProductReq r) { return s.update(id, r); }
  @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { s.delete(id); }
}
