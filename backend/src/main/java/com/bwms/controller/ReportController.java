package com.bwms.controller;
import com.bwms.dto.ReportDtos.ReportTable;
import com.bwms.service.ReportService;
import com.bwms.util.ReportExporter;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/reports")
public class ReportController {
  private final ReportService s;
  public ReportController(ReportService s) { this.s = s; }
  @GetMapping("/{type}")
  public ResponseEntity<?> report(@PathVariable String type, @RequestParam(required = false) Integer month, @RequestParam(required = false) Integer year,
      @RequestParam(required = false) Long hostelId, @RequestParam(required = false) Long tenderId, @RequestParam(defaultValue = "json") String format) throws Exception {
    ReportTable t = s.build(type, month, year, hostelId, tenderId);
    if ("pdf".equals(format)) return file(ReportExporter.pdf(t), "application/pdf", type + ".pdf");
    if ("excel".equals(format)) return file(ReportExporter.excel(t), "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", type + ".xlsx");
    return ResponseEntity.ok(t);
  }
  private ResponseEntity<byte[]> file(byte[] b, String mime, String name) {
    return ResponseEntity.ok().contentType(MediaType.parseMediaType(mime)).header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + name).body(b);
  }
}
