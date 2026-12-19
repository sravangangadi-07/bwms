package com.bwms.entity;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.*;
@Entity @Table(name = "supplies")
public class Supply {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  @ManyToOne @JoinColumn(name = "tender_id") public Tender tender;
  @ManyToOne @JoinColumn(name = "hostel_id") public Hostel hostel;
  public LocalDate supplyDate;
  public String notes;
  @Column(name = "bill_id") public Long billId;
  @OneToMany(mappedBy = "supply", cascade = CascadeType.ALL, orphanRemoval = true) public List<SupplyItem> items = new ArrayList<>();
}
