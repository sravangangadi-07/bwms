package com.bwms.service;
import com.bwms.dto.BillDtos.*;
import com.bwms.entity.*;
import com.bwms.exception.GlobalExceptionHandler.*;
import com.bwms.repository.*;
import java.math.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class BillService {
  private final BillRepository bills; private final TenderRepository tenders; private final SupplyRepository supplies;
  public BillService(BillRepository b, TenderRepository t, SupplyRepository s) { bills = b; tenders = t; supplies = s; }

  BillRes toRes(Bill b) {
    List<BillItemRes> items = b.items.stream().map(i -> new BillItemRes(i.id, i.product.name, i.product.unit, i.billedQuantity, i.rate, i.amount,
        i.receivedQuantity, i.receivedQuantity == null ? null : i.billedQuantity.subtract(i.receivedQuantity))).toList();
    return new BillRes(b.id, b.billNo, b.billDate, b.hostel.id, b.hostel.name, b.tender.id, b.tender.tenderNo, b.totalAmount,
        b.receiptStatus, b.receivedDate, b.receiverName, b.receiptRemarks, items);
  }
  @Transactional(readOnly = true)
  public Page<BillRes> list(String q, String status, Integer m, Integer y, Long h, int page, int size) {
    return bills.search(q, status, m, y, h, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "billDate", "id"))).map(this::toRes);
  }
  @Transactional(readOnly = true)
  public List<BillRes> printList(Integer m, Integer y, String status) {
    return bills.search("", status, m, y, null, PageRequest.of(0, 5000, Sort.by("billNo"))).map(this::toRes).getContent();
  }
  @Transactional(readOnly = true)
  public BillRes get(Long id) { return toRes(bills.findById(id).orElseThrow(() -> new ResourceNotFoundException("Bill not found"))); }

  @Transactional(readOnly = true)
  public List<SupplySummary> unbilled(Long tenderId) {
    return supplies.findUnbilledByTender(tenderId).stream().map(s -> new SupplySummary(s.id, s.supplyDate,
        s.items.stream().map(i -> i.product.name + " " + i.quantity + " " + i.product.unit).collect(Collectors.joining(", ")),
        s.items.stream().map(i -> i.quantity.multiply(i.rateApplied)).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP))).toList();
  }

  /** A bill can be created at any time. It never waits for receipt confirmation. */
  @Transactional
  public BillRes create(BillReq r) {
    Tender t = tenders.findById(r.tenderId()).orElseThrow(() -> new ResourceNotFoundException("Tender not found"));
    List<Supply> ss = supplies.findAllById(r.supplyIds());
    if (ss.size() != new HashSet<>(r.supplyIds()).size()) throw new ResourceNotFoundException("Supply not found");
    for (Supply s : ss) {
      if (!s.tender.id.equals(t.id)) throw new BusinessRuleException("A selected supply belongs to a different tender");
      if (s.billId != null) throw new BusinessRuleException("A selected supply is already billed");
    }
    return toRes(build(t, ss, r.billDate()));
  }

  private Bill build(Tender t, List<Supply> ss, LocalDate billDate) {
    Map<String, BillItem> lines = new LinkedHashMap<>();
    for (Supply s : ss) for (SupplyItem si : s.items) {
      BillItem bi = lines.get(si.product.id + "|" + si.rateApplied.toPlainString());
      if (bi == null) {
        bi = new BillItem(); bi.product = si.product; bi.rate = si.rateApplied; bi.billedQuantity = BigDecimal.ZERO;
        lines.put(si.product.id + "|" + si.rateApplied.toPlainString(), bi);
      }
      bi.billedQuantity = bi.billedQuantity.add(si.quantity);
    }
    Bill b = new Bill(); b.billNo = nextNo(billDate); b.billDate = billDate; b.hostel = t.hostel; b.tender = t;
    BigDecimal total = BigDecimal.ZERO;
    for (BillItem bi : lines.values()) {
      bi.bill = b; bi.amount = bi.billedQuantity.multiply(bi.rate).setScale(2, RoundingMode.HALF_UP); // Amount = Quantity x Rate
      total = total.add(bi.amount); b.items.add(bi);
    }
    b.totalAmount = total; b.receiptStatus = "PENDING";
    Bill saved = bills.save(b);
    ss.forEach(s -> s.billId = saved.id);
    supplies.saveAll(ss);
    return saved;
  }

  private String nextNo(LocalDate d) {
    int fy = d.getMonthValue() >= 4 ? d.getYear() : d.getYear() - 1;
    String prefix = "BILL/" + fy + "-" + String.format("%02d", (fy + 1) % 100) + "/";
    long n = bills.countByBillNoStartingWith(prefix); String no;
    do { no = prefix + String.format("%04d", ++n); } while (bills.existsByBillNo(no));
    return no;
  }

  /** One bill per active tender from that month's unbilled supplies. All or nothing. */
  @Transactional
  public MonthlyResult monthly(MonthlyReq r) {
    LocalDate from = LocalDate.of(r.year(), r.month(), 1), to = from.withDayOfMonth(from.lengthOfMonth());
    List<String> created = new ArrayList<>(), skipped = new ArrayList<>();
    for (Tender t : tenders.search("", "ACTIVE", PageRequest.of(0, 1000)).getContent()) {
      if (r.tenderIds() != null && !r.tenderIds().isEmpty() && !r.tenderIds().contains(t.id)) continue;
      List<Supply> ss = supplies.findUnbilled(t.id, from, to);
      if (ss.isEmpty()) skipped.add(t.tenderNo + ": no unbilled supplies"); else created.add(build(t, ss, to).billNo);
    }
    return new MonthlyResult(created, skipped);
  }

  /** Only receipt fields change. Billed quantity, rate and amount are never touched. */
  @Transactional
  public BillRes receipt(Long id, ReceiptReq r) {
    Bill b = bills.findById(id).orElseThrow(() -> new ResourceNotFoundException("Bill not found"));
    Map<Long, BillItem> m = b.items.stream().collect(Collectors.toMap(i -> i.id, i -> i));
    for (ReceiptItemReq ri : r.items()) {
      BillItem bi = m.get(ri.billItemId());
      if (bi == null) throw new BusinessRuleException("Item does not belong to this bill");
      bi.receivedQuantity = ri.receivedQuantity();
    }
    b.receivedDate = r.receivedDate(); b.receiverName = r.receiverName(); b.receiptRemarks = r.remarks();
    boolean any = b.items.stream().anyMatch(i -> i.receivedQuantity != null);
    boolean allEqual = b.items.stream().allMatch(i -> i.receivedQuantity != null && i.receivedQuantity.compareTo(i.billedQuantity) == 0);
    b.receiptStatus = !any ? "PENDING" : allEqual ? "RECEIVED" : "PARTIALLY_RECEIVED";
    return toRes(bills.save(b));
  }
}
