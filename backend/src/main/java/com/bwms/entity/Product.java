package com.bwms.entity;
import jakarta.persistence.*;
@Entity @Table(name = "products")
public class Product {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  public String name, unit;
  @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "category_id") public ProductCategory category;
  public boolean active = true;
}
