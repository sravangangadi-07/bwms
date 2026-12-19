package com.bwms.service;
import com.bwms.dto.OpsDtos.*;
import com.bwms.entity.*;
import com.bwms.exception.GlobalExceptionHandler.*;
import com.bwms.repository.*;
import java.math.*;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class TenderService {
  private final TenderRepository tenders; private final HostelRepository hostels;
  private final ProductRepository products; private final SupplyItemRepository supplyItems;
  public TenderService(TenderRepository t, HostelRepository h, ProductRepository p, SupplyItemRepository s) { tenders = t; hostels = h; products = p; supplyItems = s; }
  public Map<Long, BigDecimal> usage(Long tenderId) {
    Map<Long, BigDecimal> m = new HashMap<>();
    for (Object[] o : supplyItems.usage(tenderId)) m.put((Long) o[0], (BigDecimal) o[1]);
    return m;
  }
  TenderRes toRes(Tender t) {
    Map<Long, BigDecimal> used = t.id == null ? Map.of() : usage(t.id);
    List<TenderItemRes> items = t.items.stream().map(i -> {
      BigDecimal u = used.getOrDefault(i.product.id, BigDecimal.ZERO);
      double pct = i.tenderQuantity.signum() == 0 ? 0 : u.multiply(BigDecimal.valueOf(100)).divide(i.tenderQuantity, 1, RoundingMode.HALF_UP).doubleValue();
      return new TenderItemRes(i.product.id, i.product.name, i.product.unit, i.tenderQuantity, u, pct);
    }).collect(Collectors.toList());
    return new TenderRes(t.id, t.tenderNo, t.hostel.id, t.hostel.name, t.startDate, t.endDate, t.status, items);
  }
  @Transactional(readOnly = true)
  public Page<TenderRes> list(String q, String status, int page, int size) {
    return tenders.search(q, status, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "startDate"))).map(this::toRes);
  }
  @Transactional(readOnly = true)
  public TenderRes get(Long id) { return toRes(tenders.findById(id).orElseThrow(() -> new ResourceNotFoundException("Tender not found"))); }
  @Transactional public TenderRes create(TenderReq r) { return save(new Tender(), r); }
  @Transactional public TenderRes update(Long id, TenderReq r) {
    return save(tenders.findById(id).orElseThrow(() -> new ResourceNotFoundException("Tender not found")), r);
  }
  private TenderRes save(Tender t, TenderReq r) {
    if (r.endDate().isBefore(r.startDate())) throw new BusinessRuleException("End date must be on or after the start date");
    t.tenderNo = r.tenderNo().trim();
    t.hostel = hostels.findById(r.hostelId()).orElseThrow(() -> new ResourceNotFoundException("Hostel not found"));
    t.startDate = r.startDate(); t.endDate = r.endDate();
    t.status = "CLOSED".equals(r.status()) ? "CLOSED" : "ACTIVE";
    Map<Long, TenderItem> existing = t.items.stream().collect(Collectors.toMap(i -> i.product.id, i -> i));
    Set<Long> keep = new HashSet<>();
    for (ItemReq ir : r.items()) {
      if (!keep.add(ir.productId())) throw new BusinessRuleException("Same product added twice in this tender");
      TenderItem ti = existing.get(ir.productId());
      if (ti == null) {
        ti = new TenderItem(); ti.tender = t;
        ti.product = products.findById(ir.productId()).orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        t.items.add(ti);
      }
      ti.tenderQuantity = ir.quantity();
    }
    t.items.removeIf(i -> !keep.contains(i.product.id));
    return toRes(tenders.save(t));
  }
  public void delete(Long id) { tenders.deleteById(id); }
}
