package com.bwms.controller;
import com.bwms.dto.OpsDtos.*;
import com.bwms.service.TenderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/tenders")
public class TenderController {
  private final TenderService s;
  public TenderController(TenderService s) { this.s = s; }
  @GetMapping public Page<TenderRes> list(@RequestParam(defaultValue = "") String search, @RequestParam(defaultValue = "") String status, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) { return s.list(search, status, page, size); }
  @GetMapping("/{id}") public TenderRes get(@PathVariable Long id) { return s.get(id); }
  @PostMapping @ResponseStatus(HttpStatus.CREATED) public TenderRes create(@Valid @RequestBody TenderReq r) { return s.create(r); }
  @PutMapping("/{id}") public TenderRes update(@PathVariable Long id, @Valid @RequestBody TenderReq r) { return s.update(id, r); }
  @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { s.delete(id); }
}
