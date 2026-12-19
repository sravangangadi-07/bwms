package com.bwms.controller;
import com.bwms.dto.AuthDtos.*;
import com.bwms.repository.UserRepository;
import com.bwms.security.JwtService;
import com.bwms.service.GoogleAuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/auth")
public class AuthController {
  public record GoogleLoginRequest(@NotBlank String idToken) {}
  private final AuthenticationManager am; private final JwtService jwt; private final UserRepository users; private final GoogleAuthService google;
  public AuthController(AuthenticationManager am, JwtService jwt, UserRepository users, GoogleAuthService google) { this.am = am; this.jwt = jwt; this.users = users; this.google = google; }
  @PostMapping("/login")
  public LoginResponse login(@Valid @RequestBody LoginRequest r) {
    am.authenticate(new UsernamePasswordAuthenticationToken(r.username(), r.password()));
    var u = users.findByUsernameOrEmail(r.username(), r.username()).orElseThrow();
    return new LoginResponse(jwt.generate(u.getUsername(), u.getRole().name()), u.getUsername(), u.getRole().name());
  }
  @PostMapping("/google")
  public LoginResponse googleLogin(@Valid @RequestBody GoogleLoginRequest r) {
    var u = google.authenticate(r.idToken());
    return new LoginResponse(jwt.generate(u.getUsername(), u.getRole().name()), u.getUsername(), u.getRole().name());
  }
  @GetMapping("/me")
  public LoginResponse me(Authentication a) {
    var u = users.findByUsernameOrEmail(a.getName(), a.getName()).orElseThrow();
    return new LoginResponse(null, u.getUsername(), u.getRole().name());
  }
}
