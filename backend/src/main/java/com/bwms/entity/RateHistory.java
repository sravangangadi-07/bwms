package com.bwms.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity @Table(name = "rate_history")
public class RateHistory {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  @ManyToOne @JoinColumn(name = "product_id") public Product product;
  @ManyToOne @JoinColumn(name = "tender_id") public Tender tender;
  public BigDecimal rate;
  public LocalDate effectiveFrom, effectiveTo;
}
