package com.bwms.service;
import com.bwms.dto.OpsDtos.*;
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
public class SupplyService {
  private final SupplyRepository supplies; private final TenderRepository tenders;
  private final RateService rates; private final TenderService tenderService;
  public SupplyService(SupplyRepository s, TenderRepository t, RateService r, TenderService ts) { supplies = s; tenders = t; rates = r; tenderService = ts; }
  private SupplyRes toRes(Supply s, List<String> warnings) {
    List<SupplyItemRes> items = s.items.stream().map(i -> new SupplyItemRes(i.product.name, i.product.unit, i.quantity, i.rateApplied,
        i.quantity.multiply(i.rateApplied).setScale(2, RoundingMode.HALF_UP))).toList();
    BigDecimal total = items.stream().map(SupplyItemRes::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    return new SupplyRes(s.id, s.tender.id, s.tender.tenderNo, s.hostel.name, s.supplyDate, s.notes, items, total, warnings);
  }
  @Transactional(readOnly = true)
  public Page<SupplyRes> list(Long tenderId, Long hostelId, LocalDate from, LocalDate to, int page, int size) {
    return supplies.search(tenderId, hostelId, from, to, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "supplyDate", "id")))
        .map(s -> toRes(s, List.of()));
  }
  @Transactional
  public SupplyRes create(SupplyReq r) {
    Tender t = tenders.findById(r.tenderId()).orElseThrow(() -> new ResourceNotFoundException("Tender not found"));
    if (!"ACTIVE".equals(t.status)) throw new BusinessRuleException("This tender is closed");
    if (r.supplyDate().isBefore(t.startDate) || r.supplyDate().isAfter(t.endDate))
      throw new BusinessRuleException("Supply date is outside the tender period (" + t.startDate + " to " + t.endDate + ")");
    Map<Long, TenderItem> allowed = t.items.stream().collect(Collectors.toMap(i -> i.product.id, i -> i));
    Map<Long, BigDecimal> used = tenderService.usage(t.id);
    Supply s = new Supply(); s.tender = t; s.hostel = t.hostel; s.supplyDate = r.supplyDate(); s.notes = r.notes();
    List<String> warnings = new ArrayList<>(); Set<Long> seen = new HashSet<>();
    for (ItemReq ir : r.items()) {
      TenderItem ti = allowed.get(ir.productId());
      if (ti == null) throw new BusinessRuleException("A selected product is not part of this tender");
      if (!seen.add(ir.productId())) throw new BusinessRuleException("Same product added twice in this supply");
      BigDecimal rate = rates.applicableRate(ir.productId(), t.id, r.supplyDate());
      if (rate == null) throw new BusinessRuleException("No rate set for " + ti.product.name + " on " + r.supplyDate());
      SupplyItem si = new SupplyItem(); si.supply = s; si.product = ti.product; si.quantity = ir.quantity(); si.rateApplied = rate;
      s.items.add(si);
      BigDecimal total = used.getOrDefault(ti.product.id, BigDecimal.ZERO).add(ir.quantity());
      BigDecimal pct = total.multiply(BigDecimal.valueOf(100)).divide(ti.tenderQuantity, 1, RoundingMode.HALF_UP);
      if (pct.compareTo(BigDecimal.valueOf(100)) > 0) warnings.add(ti.product.name + " exceeds the tender quantity (" + pct + "% used)");
      else if (pct.compareTo(BigDecimal.valueOf(90)) >= 0) warnings.add(ti.product.name + " is at " + pct + "% of the tender quantity");
    }
    return toRes(supplies.save(s), warnings);
  }
  public void delete(Long id) {
    Supply s = supplies.findById(id).orElseThrow(() -> new ResourceNotFoundException("Supply not found"));
    if (s.billId != null) throw new BusinessRuleException("This supply is already billed and cannot be deleted");
    supplies.delete(s);
  }
}
