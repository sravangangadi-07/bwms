package com.bwms.controller;
import com.bwms.entity.BusinessProfile;
import com.bwms.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/business-profile")
public class BusinessProfileController {
  private final ProfileService s;
  public BusinessProfileController(ProfileService s) { this.s = s; }
  @GetMapping public BusinessProfile get() { return s.get(); }
  @PutMapping @PreAuthorize("hasRole('ADMIN')") public BusinessProfile save(@Valid @RequestBody BusinessProfile p) { return s.save(p); }
}
