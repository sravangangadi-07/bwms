package com.bwms.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
@Entity @Table(name = "bills")
public class Bill {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  public String billNo;
  public LocalDate billDate;
  @ManyToOne @JoinColumn(name = "hostel_id") public Hostel hostel;
  @ManyToOne @JoinColumn(name = "tender_id") public Tender tender;
  public BigDecimal totalAmount;
  public String receiptStatus = "PENDING";
  public LocalDate receivedDate;
  public String receiverName, receiptRemarks;
  @OneToMany(mappedBy = "bill", cascade = CascadeType.ALL, orphanRemoval = true) public List<BillItem> items = new ArrayList<>();
}
