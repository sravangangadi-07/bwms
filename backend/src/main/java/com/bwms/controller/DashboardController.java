package com.bwms.controller;
import com.bwms.dto.ReportDtos.DashboardRes;
import com.bwms.service.DashboardService;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/dashboard")
public class DashboardController {
  private final DashboardService s;
  public DashboardController(DashboardService s) { this.s = s; }
  @GetMapping("/summary") public DashboardRes summary() { return s.summary(); }
}
