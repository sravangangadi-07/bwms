package com.bwms.controller;
import com.bwms.dto.UserDtos.ChangePasswordReq;
import com.bwms.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/account")
public class AccountController {
  private final UserService s;
  public AccountController(UserService s) { this.s = s; }
  @PostMapping("/password") @ResponseStatus(HttpStatus.NO_CONTENT)
  public void change(@Valid @RequestBody ChangePasswordReq r, Authentication a) { s.changeOwnPassword(a.getName(), r.currentPassword(), r.newPassword()); }
}
