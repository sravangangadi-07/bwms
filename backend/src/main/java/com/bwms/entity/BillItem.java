package com.bwms.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name = "bill_items")
public class BillItem {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  @ManyToOne @JoinColumn(name = "bill_id") public Bill bill;
  @ManyToOne @JoinColumn(name = "product_id") public Product product;
  /** Written once at billing time and never changed. */
  public BigDecimal billedQuantity, rate, amount;
  /** Filled later from the warden's signed copy. */
  public BigDecimal receivedQuantity;
}
