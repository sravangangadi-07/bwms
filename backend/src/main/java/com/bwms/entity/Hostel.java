package com.bwms.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
@Entity @Table(name = "hostels")
public class Hostel {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  @NotBlank public String name;
  public String address, wardenName, contact;
  public boolean active = true;
}
