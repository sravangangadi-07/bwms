package com.bwms.controller;
import com.bwms.dto.OpsDtos.*;
import com.bwms.exception.GlobalExceptionHandler.ResourceNotFoundException;
import com.bwms.service.RateService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/rates")
public class RateController {
  private final RateService s;
  public RateController(RateService s) { this.s = s; }
  @GetMapping public List<RateRes> list(@RequestParam(required = false) Long productId) { return s.list(productId); }
  @GetMapping("/applicable")
  public Map<String, Object> applicable(@RequestParam Long productId, @RequestParam(required = false) Long tenderId, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
    BigDecimal r = s.applicableRate(productId, tenderId, date);
    if (r == null) throw new ResourceNotFoundException("No rate found for that date");
    return Map.of("rate", r);
  }
  @PostMapping @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.CREATED) public RateRes set(@Valid @RequestBody RateReq r) { return s.set(r); }
}
