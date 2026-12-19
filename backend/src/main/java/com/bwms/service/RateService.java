package com.bwms.service;
import com.bwms.dto.OpsDtos.*;
import com.bwms.entity.*;
import com.bwms.exception.GlobalExceptionHandler.*;
import com.bwms.repository.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class RateService {
  private final RateRepository repo; private final ProductRepository products; private final TenderRepository tenders;
  public RateService(RateRepository r, ProductRepository p, TenderRepository t) { repo = r; products = p; tenders = t; }
  private RateRes toRes(RateHistory r) {
    return new RateRes(r.id, r.product.id, r.product.name, r.tender == null ? null : r.tender.id,
        r.tender == null ? null : r.tender.tenderNo, r.rate, r.effectiveFrom, r.effectiveTo);
  }
  @Transactional(readOnly = true)
  public List<RateRes> list(Long productId) {
    return (productId == null ? repo.findAllByOrderByEffectiveFromDesc() : repo.findByProductIdOrderByEffectiveFromDesc(productId))
        .stream().map(this::toRes).toList();
  }
  /** Adds a new rate. The previous open rate is closed, never overwritten. */
  @Transactional
  public RateRes set(RateReq r) {
    Product p = products.findById(r.productId()).orElseThrow(() -> new ResourceNotFoundException("Product not found"));
    Tender t = r.tenderId() == null ? null : tenders.findById(r.tenderId()).orElseThrow(() -> new ResourceNotFoundException("Tender not found"));
    RateHistory open = t == null ? repo.findFirstByProductIdAndTenderIsNullAndEffectiveToIsNull(p.id)
        : repo.findFirstByProductIdAndTenderIdAndEffectiveToIsNull(p.id, t.id);
    if (open != null) {
      if (!r.effectiveFrom().isAfter(open.effectiveFrom))
        throw new BusinessRuleException("New rate must start after the current rate's start date (" + open.effectiveFrom + ")");
      open.effectiveTo = r.effectiveFrom().minusDays(1);
      repo.save(open);
    }
    RateHistory n = new RateHistory();
    n.product = p; n.tender = t; n.rate = r.rate(); n.effectiveFrom = r.effectiveFrom();
    return toRes(repo.save(n));
  }
  /** Rate valid on a date: tender-specific first, otherwise the product's general rate. */
  @Transactional(readOnly = true)
  public BigDecimal applicableRate(Long productId, Long tenderId, LocalDate date) {
    if (tenderId != null) {
      List<RateHistory> l = repo.findApplicable(productId, tenderId, date);
      if (!l.isEmpty()) return l.get(0).rate;
    }
    List<RateHistory> g = repo.findApplicableGeneral(productId, date);
    return g.isEmpty() ? null : g.get(0).rate;
  }
}
