package com.bwms.controller;
import com.bwms.entity.Hostel;
import com.bwms.service.HostelService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/hostels")
public class HostelController {
  private final HostelService s;
  public HostelController(HostelService s) { this.s = s; }
  @GetMapping public Page<Hostel> list(@RequestParam(defaultValue = "") String search, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) { return s.list(search, page, size); }
  @PostMapping @ResponseStatus(HttpStatus.CREATED) public Hostel create(@Valid @RequestBody Hostel h) { return s.create(h); }
  @PutMapping("/{id}") public Hostel update(@PathVariable Long id, @Valid @RequestBody Hostel h) { return s.update(id, h); }
  @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { s.delete(id); }
}
