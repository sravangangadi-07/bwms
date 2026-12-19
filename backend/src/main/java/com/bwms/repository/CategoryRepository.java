package com.bwms.repository;
import com.bwms.entity.ProductCategory;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CategoryRepository extends JpaRepository<ProductCategory, Long> {}
