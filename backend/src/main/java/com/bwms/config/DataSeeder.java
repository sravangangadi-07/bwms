package com.bwms.config;
import com.bwms.entity.User;
import com.bwms.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
public class DataSeeder {
  @Bean CommandLineRunner seedAdmin(UserRepository repo, PasswordEncoder enc,
      @Value("${app.admin.username}") String un, @Value("${app.admin.password}") String pw) {
    return args -> {
      if (repo.existsByUsername(un)) return;
      User u = new User(); u.setUsername(un); u.setEmail(un + "@local"); u.setPasswordHash(enc.encode(pw)); u.setRole(User.Role.ADMIN);
      repo.save(u);
    };
  }
}
