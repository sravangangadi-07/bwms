package com.bwms.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name = "supply_items")
public class SupplyItem {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  @ManyToOne @JoinColumn(name = "supply_id") public Supply supply;
  @ManyToOne @JoinColumn(name = "product_id") public Product product;
  public BigDecimal quantity, rateApplied;
}
