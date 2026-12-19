package com.bwms.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
@Entity @Table(name = "business_profile")
public class BusinessProfile {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  @NotBlank public String name;
  public String address, gstin, phone, email;
}
