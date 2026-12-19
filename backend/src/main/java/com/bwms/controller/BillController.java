package com.bwms.controller;
import com.bwms.dto.BillDtos.*;
import com.bwms.service.BillService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/bills")
public class BillController {
  private final BillService s;
  public BillController(BillService s) { this.s = s; }
  @GetMapping public Page<BillRes> list(@RequestParam(defaultValue = "") String search, @RequestParam(defaultValue = "") String status,
      @RequestParam(required = false) Integer month, @RequestParam(required = false) Integer year, @RequestParam(required = false) Long hostelId,
      @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) { return s.list(search, status, month, year, hostelId, page, size); }
  @GetMapping("/print") public List<BillRes> print(@RequestParam(required = false) Integer month, @RequestParam(required = false) Integer year, @RequestParam(defaultValue = "") String status) { return s.printList(month, year, status); }
  @GetMapping("/unbilled-supplies") public List<SupplySummary> unbilled(@RequestParam Long tenderId) { return s.unbilled(tenderId); }
  @GetMapping("/{id}") public BillRes get(@PathVariable Long id) { return s.get(id); }
  @PostMapping @ResponseStatus(HttpStatus.CREATED) public BillRes create(@Valid @RequestBody BillReq r) { return s.create(r); }
  @PostMapping("/monthly") public MonthlyResult monthly(@Valid @RequestBody MonthlyReq r) { return s.monthly(r); }
  @PutMapping("/{id}/receipt") public BillRes receipt(@PathVariable Long id, @Valid @RequestBody ReceiptReq r) { return s.receipt(id, r); }
}
