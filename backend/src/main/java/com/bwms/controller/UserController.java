package com.bwms.controller;
import com.bwms.dto.UserDtos.*;
import com.bwms.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
/** All /api/users endpoints are ADMIN-only (see SecurityConfig). */
@RestController @RequestMapping("/api/users")
public class UserController {
  private final UserService s;
  public UserController(UserService s) { this.s = s; }
  @GetMapping public List<UserRes> list() { return s.list(); }
  @PostMapping @ResponseStatus(HttpStatus.CREATED) public UserRes create(@Valid @RequestBody UserReq r) { return s.create(r); }
  @PutMapping("/{id}") public UserRes update(@PathVariable Long id, @Valid @RequestBody UserReq r, Authentication a) { return s.update(id, r, a.getName()); }
  @PatchMapping("/{id}/status") public UserRes status(@PathVariable Long id, @RequestParam boolean active, Authentication a) { return s.setActive(id, active, a.getName()); }
  @PatchMapping("/{id}/password") @ResponseStatus(HttpStatus.NO_CONTENT) public void reset(@PathVariable Long id, @Valid @RequestBody PasswordReq r) { s.resetPassword(id, r.newPassword()); }
}
