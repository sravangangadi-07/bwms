package com.bwms.entity;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.*;
@Entity @Table(name = "tenders")
public class Tender {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  public String tenderNo;
  @ManyToOne @JoinColumn(name = "hostel_id") public Hostel hostel;
  public LocalDate startDate, endDate;
  public String status = "ACTIVE";
  @OneToMany(mappedBy = "tender", cascade = CascadeType.ALL, orphanRemoval = true) public List<TenderItem> items = new ArrayList<>();
}
