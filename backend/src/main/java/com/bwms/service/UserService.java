package com.bwms.service;
import com.bwms.dto.UserDtos.*;
import com.bwms.entity.User;
import com.bwms.exception.GlobalExceptionHandler.*;
import com.bwms.repository.UserRepository;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
@Service
public class UserService {
  private final UserRepository repo; private final PasswordEncoder encoder;
  public UserService(UserRepository repo, PasswordEncoder encoder) { this.repo = repo; this.encoder = encoder; }
  private UserRes toRes(User u) { return new UserRes(u.getId(), u.getUsername(), u.getEmail(), u.getRole().name(), u.isActive()); }
  private User find(Long id) { return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found")); }
  public List<UserRes> list() { return repo.findAll().stream().sorted((a, b) -> a.getUsername().compareToIgnoreCase(b.getUsername())).map(this::toRes).toList(); }
  public UserRes create(UserReq r) {
    if (r.password() == null || r.password().length() < 8) throw new BusinessRuleException("Password must be at least 8 characters");
    if (repo.existsByUsername(r.username())) throw new BusinessRuleException("Username already exists");
    if (repo.existsByEmail(r.email())) throw new BusinessRuleException("Email already exists");
    User u = new User(); u.setUsername(r.username().trim()); u.setEmail(r.email().trim());
    u.setPasswordHash(encoder.encode(r.password())); u.setRole(r.role());
    return toRes(repo.save(u));
  }
  /** Username is not changed (it identifies the user in login tokens). */
  public UserRes update(Long id, UserReq r, String currentUser) {
    User u = find(id);
    if (!u.getEmail().equalsIgnoreCase(r.email()) && repo.existsByEmail(r.email())) throw new BusinessRuleException("Email already exists");
    if (u.getRole() == User.Role.ADMIN && r.role() != User.Role.ADMIN) {
      if (u.getUsername().equals(currentUser)) throw new BusinessRuleException("You cannot remove your own admin role");
      if (u.isActive() && repo.countByRoleAndActive(User.Role.ADMIN, true) <= 1) throw new BusinessRuleException("At least one active admin is required");
    }
    u.setEmail(r.email().trim()); u.setRole(r.role());
    return toRes(repo.save(u));
  }
  public UserRes setActive(Long id, boolean active, String currentUser) {
    User u = find(id);
    if (!active) {
      if (u.getUsername().equals(currentUser)) throw new BusinessRuleException("You cannot disable your own account");
      if (u.getRole() == User.Role.ADMIN && repo.countByRoleAndActive(User.Role.ADMIN, true) <= 1) throw new BusinessRuleException("At least one active admin is required");
    }
    u.setActive(active);
    return toRes(repo.save(u));
  }
  public void resetPassword(Long id, String newPassword) { User u = find(id); u.setPasswordHash(encoder.encode(newPassword)); repo.save(u); }
  public void changeOwnPassword(String username, String current, String next) {
    User u = repo.findByUsernameOrEmail(username, username).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    if (!encoder.matches(current, u.getPasswordHash())) throw new BusinessRuleException("Current password is incorrect");
    u.setPasswordHash(encoder.encode(next)); repo.save(u);
  }
}
