package com.bwms.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name = "tender_items")
public class TenderItem {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  @ManyToOne @JoinColumn(name = "tender_id") public Tender tender;
  @ManyToOne @JoinColumn(name = "product_id") public Product product;
  public BigDecimal tenderQuantity;
}
