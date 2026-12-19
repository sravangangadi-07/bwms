package com.bwms.security;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
@Component
public class JwtAuthFilter extends OncePerRequestFilter {
  private final JwtService jwt; private final UserDetailsService uds;
  public JwtAuthFilter(JwtService jwt, UserDetailsService uds) { this.jwt = jwt; this.uds = uds; }
  @Override protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
      throws ServletException, IOException {
    String h = req.getHeader("Authorization");
    if (h != null && h.startsWith("Bearer ") && SecurityContextHolder.getContext().getAuthentication() == null) {
      String username = jwt.validateAndGetUsername(h.substring(7));
      if (username != null) {
        try {
          UserDetails u = uds.loadUserByUsername(username);
          if (u.isEnabled()) SecurityContextHolder.getContext().setAuthentication(
              new UsernamePasswordAuthenticationToken(u, null, u.getAuthorities()));
        } catch (UsernameNotFoundException ignored) { }
      }
    }
    chain.doFilter(req, res);
  }
}
