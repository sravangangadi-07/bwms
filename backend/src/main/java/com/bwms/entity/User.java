package com.bwms.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name = "users")
public class User {
  public enum Role { ADMIN, STAFF }
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @Column(nullable = false, unique = true) private String username;
  @Column(nullable = false, unique = true) private String email;
  @Column(name = "password_hash", nullable = false) private String passwordHash;
  @Enumerated(EnumType.STRING) @Column(nullable = false) private Role role;
  private boolean active = true;
  @Column(name = "created_at", insertable = false, updatable = false) private LocalDateTime createdAt;
  public Long getId() { return id; }
  public String getUsername() { return username; } public void setUsername(String v) { username = v; }
  public String getEmail() { return email; } public void setEmail(String v) { email = v; }
  public String getPasswordHash() { return passwordHash; } public void setPasswordHash(String v) { passwordHash = v; }
  public Role getRole() { return role; } public void setRole(Role v) { role = v; }
  public boolean isActive() { return active; } public void setActive(boolean v) { active = v; }
}
