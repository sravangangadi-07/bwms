package com.bwms.service;
import com.bwms.dto.OpsDtos.TenderRes;
import com.bwms.dto.ReportDtos.ReportTable;
import com.bwms.entity.*;
import com.bwms.exception.GlobalExceptionHandler.*;
import com.bwms.repository.*;
import java.math.*;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class ReportService {
  private final SupplyRepository supplies; private final BillRepository bills; private final TenderRepository tenders; private final TenderService tenderService;
  public ReportService(SupplyRepository s, BillRepository b, TenderRepository t, TenderService ts) { supplies = s; bills = b; tenders = t; tenderService = ts; }
  private static String m(BigDecimal b) { return b.setScale(2, RoundingMode.HALF_UP).toPlainString(); }
  private static BigDecimal amt(Supply s) { return s.items.stream().map(i -> i.quantity.multiply(i.rateApplied)).reduce(BigDecimal.ZERO, BigDecimal::add); }
  private static String status(String s) { return s.replace('_', ' '); }
  private static LocalDate[] range(Integer month, Integer year) {
    int y = year == null ? LocalDate.now().getYear() : year;
    if (month == null) return new LocalDate[]{LocalDate.of(y, 1, 1), LocalDate.of(y, 12, 31)};
    LocalDate f = LocalDate.of(y, month, 1); return new LocalDate[]{f, f.withDayOfMonth(f.lengthOfMonth())};
  }
  private List<Supply> supplyList(Integer month, Integer year, Long hostelId) {
    LocalDate[] r = range(month, year);
    return supplies.search(null, hostelId, r[0], r[1], PageRequest.of(0, 100000, Sort.by("supplyDate", "id"))).getContent();
  }
  private List<Bill> billList(Integer month, Integer year, Long hostelId) {
    return bills.search("", "", month, year, hostelId, PageRequest.of(0, 100000, Sort.by("billDate", "billNo"))).getContent();
  }
  private String period(Integer month, Integer year) {
    int y = year == null ? LocalDate.now().getYear() : year;
    return month == null ? String.valueOf(y) : java.time.Month.of(month).getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + y;
  }
  @Transactional(readOnly = true)
  public ReportTable build(String type, Integer month, Integer year, Long hostelId, Long tenderId) {
    List<List<String>> rows = new ArrayList<>(); BigDecimal total = BigDecimal.ZERO;
    switch (type) {
      case "supply-monthly" -> {
        if (month == null) throw new BusinessRuleException("Select a month");
        for (Supply s : supplyList(month, year, null)) for (SupplyItem i : s.items) {
          BigDecimal a = i.quantity.multiply(i.rateApplied); total = total.add(a);
          rows.add(List.of(s.supplyDate.toString(), s.hostel.name, s.tender.tenderNo, i.product.name, i.quantity + " " + i.product.unit, m(i.rateApplied), m(a)));
        }
        return new ReportTable("Monthly Supply Report - " + period(month, year), List.of("Date", "Hostel", "Tender", "Product", "Quantity", "Rate (Rs.)", "Amount (Rs.)"), rows, List.of("Total", "", "", "", "", "", m(total)));
      }
      case "supply-yearly" -> {
        TreeMap<Integer, BigDecimal> amounts = new TreeMap<>(); Map<Integer, Integer> counts = new HashMap<>();
        for (Supply s : supplyList(null, year, null)) { int mo = s.supplyDate.getMonthValue(); amounts.merge(mo, amt(s), BigDecimal::add); counts.merge(mo, 1, Integer::sum); total = total.add(amt(s)); }
        amounts.forEach((mo, a) -> rows.add(List.of(java.time.Month.of(mo).getDisplayName(TextStyle.FULL, Locale.ENGLISH), String.valueOf(counts.get(mo)), m(a))));
        return new ReportTable("Yearly Supply Report - " + period(null, year), List.of("Month", "Supplies", "Amount (Rs.)"), rows, List.of("Total", "", m(total)));
      }
      case "bills-monthly" -> {
        if (month == null) throw new BusinessRuleException("Select a month");
        for (Bill b : billList(month, year, null)) { total = total.add(b.totalAmount); rows.add(List.of(b.billNo, b.billDate.toString(), b.hostel.name, b.tender.tenderNo, m(b.totalAmount), status(b.receiptStatus))); }
        return new ReportTable("Monthly Bill Report - " + period(month, year), List.of("Bill No", "Date", "Hostel", "Tender", "Amount (Rs.)", "Receipt"), rows, List.of("Total", "", "", "", m(total), ""));
      }
      case "bills-yearly" -> {
        int y = year == null ? LocalDate.now().getYear() : year;
        TreeMap<Integer, BigDecimal> amounts = new TreeMap<>(); Map<Integer, Integer> counts = new HashMap<>();
        for (Bill b : billList(null, y, null)) { int mo = b.billDate.getMonthValue(); amounts.merge(mo, b.totalAmount, BigDecimal::add); counts.merge(mo, 1, Integer::sum); total = total.add(b.totalAmount); }
        amounts.forEach((mo, a) -> rows.add(List.of(java.time.Month.of(mo).getDisplayName(TextStyle.FULL, Locale.ENGLISH), String.valueOf(counts.get(mo)), m(a))));
        return new ReportTable("Yearly Bill Report - " + y, List.of("Month", "Bills", "Amount (Rs.)"), rows, List.of("Total", "", m(total)));
      }
      case "hostel-statement" -> {
        if (hostelId == null) throw new BusinessRuleException("Select a hostel");
        String name = "";
        for (Bill b : billList(null, year, hostelId)) { name = b.hostel.name; total = total.add(b.totalAmount); rows.add(List.of(b.billNo, b.billDate.toString(), b.tender.tenderNo, m(b.totalAmount), status(b.receiptStatus))); }
        return new ReportTable("Hostel Statement " + name + (year == null ? "" : " - " + year), List.of("Bill No", "Date", "Tender", "Amount (Rs.)", "Receipt"), rows, List.of("Total", "", "", m(total), ""));
      }
      case "tender-supply" -> {
        if (tenderId == null) throw new BusinessRuleException("Select a tender");
        Tender t = tenders.findById(tenderId).orElseThrow(() -> new ResourceNotFoundException("Tender not found"));
        Map<Long, BigDecimal> amounts = new HashMap<>();
        for (Supply s : supplies.search(tenderId, null, null, null, PageRequest.of(0, 100000)).getContent())
          for (SupplyItem i : s.items) amounts.merge(i.product.id, i.quantity.multiply(i.rateApplied), BigDecimal::add);
        TenderRes r = tenderService.toRes(t);
        for (var i : r.items()) { BigDecimal a = amounts.getOrDefault(i.productId(), BigDecimal.ZERO); total = total.add(a);
          rows.add(List.of(i.productName(), i.tenderQuantity() + " " + i.unit(), i.suppliedQuantity() + " " + i.unit(), i.usedPercent() + "%", m(a))); }
        return new ReportTable("Tender-wise Supply - " + t.tenderNo + " (" + t.hostel.name + ")", List.of("Product", "Tender Qty", "Supplied Qty", "Used", "Amount (Rs.)"), rows, List.of("Total", "", "", "", m(total)));
      }
      case "billed-vs-received" -> {
        for (Bill b : billList(month, year, null)) for (BillItem i : b.items)
          rows.add(List.of(b.billNo, b.hostel.name, i.product.name, i.billedQuantity + " " + i.product.unit,
              i.receivedQuantity == null ? "-" : i.receivedQuantity + " " + i.product.unit,
              i.receivedQuantity == null ? "-" : i.billedQuantity.subtract(i.receivedQuantity).toPlainString(), status(b.receiptStatus)));
        return new ReportTable("Billed vs Received - " + period(month, year), List.of("Bill No", "Hostel", "Product", "Billed", "Received", "Difference", "Receipt"), rows, null);
      }
      default -> throw new BusinessRuleException("Unknown report type");
    }
  }
}
