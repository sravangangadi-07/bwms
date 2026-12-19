package com.bwms.controller;
import com.bwms.dto.OpsDtos.*;
import com.bwms.service.SupplyService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/supplies")
public class SupplyController {
  private final SupplyService s;
  public SupplyController(SupplyService s) { this.s = s; }
  @GetMapping public Page<SupplyRes> list(@RequestParam(required = false) Long tenderId, @RequestParam(required = false) Long hostelId,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
      @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) { return s.list(tenderId, hostelId, from, to, page, size); }
  @PostMapping @ResponseStatus(HttpStatus.CREATED) public SupplyRes create(@Valid @RequestBody SupplyReq r) { return s.create(r); }
  @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { s.delete(id); }
}
