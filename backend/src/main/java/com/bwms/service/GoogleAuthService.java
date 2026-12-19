package com.bwms.service;
import com.bwms.entity.User;
import com.bwms.exception.GlobalExceptionHandler.BusinessRuleException;
import com.bwms.repository.UserRepository;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
/** Verifies a Google ID token, then finds (or, for listed admin emails, creates) the matching user. */
@Service
public class GoogleAuthService {
  private final UserRepository users; private final PasswordEncoder encoder; private final String clientId; private final Set<String> adminEmails;
  public GoogleAuthService(UserRepository users, PasswordEncoder encoder, @Value("${app.google.client-id:}") String clientId,
      @Value("${app.google.admin-emails:}") String admins) {
    this.users = users; this.encoder = encoder; this.clientId = clientId;
    this.adminEmails = Arrays.stream(admins.split(",")).map(s -> s.trim().toLowerCase()).filter(s -> !s.isEmpty()).collect(Collectors.toSet());
  }
  @SuppressWarnings("unchecked")
  public User authenticate(String idToken) {
    if (clientId.isBlank() || clientId.startsWith("PASTE")) throw new BusinessRuleException("Google login is not configured on the server");
    Map<String, Object> c;
    try {
      c = RestClient.create().get().uri("https://oauth2.googleapis.com/tokeninfo?id_token={t}", idToken).retrieve().body(Map.class);
    } catch (Exception e) { throw new BusinessRuleException("Google sign-in failed. Please try again."); }
    if (c == null || !clientId.equals(c.get("aud"))) throw new BusinessRuleException("Google sign-in failed (token is not for this app)");
    String iss = String.valueOf(c.get("iss"));
    if (!iss.equals("accounts.google.com") && !iss.equals("https://accounts.google.com")) throw new BusinessRuleException("Google sign-in failed (invalid issuer)");
    if (!"true".equals(String.valueOf(c.get("email_verified")))) throw new BusinessRuleException("Your Google email is not verified");
    String email = String.valueOf(c.get("email")).toLowerCase();
    boolean listedAdmin = adminEmails.contains(email);
    User u = users.findByUsernameOrEmail(email, email).orElse(null);
    if (u == null) {
      if (!listedAdmin) throw new BusinessRuleException("This Google account is not registered. Ask the admin to add your email under Users.");
      return createAdmin(email);
    }
    if (!u.isActive()) throw new BusinessRuleException("Your account is disabled");
    if (listedAdmin && u.getRole() != User.Role.ADMIN) { u.setRole(User.Role.ADMIN); u = users.save(u); }
    return u;
  }
  private User createAdmin(String email) {
    String base = email.substring(0, email.indexOf('@')).replaceAll("[^a-z0-9]", "");
    if (base.length() < 3) base = "admin" + base;
    if (base.length() > 40) base = base.substring(0, 40);
    String name = base; int n = 1;
    while (users.existsByUsername(name)) name = base + (++n);
    User u = new User(); u.setUsername(name); u.setEmail(email); u.setRole(User.Role.ADMIN);
    u.setPasswordHash(encoder.encode(UUID.randomUUID().toString())); // random: password login stays off until an admin sets one
    return users.save(u);
  }
}
