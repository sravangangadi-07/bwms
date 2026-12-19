package com.bwms.service;
import com.bwms.dto.ReportDtos.*;
import com.bwms.entity.*;
import com.bwms.repository.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class DashboardService {
  private final BillRepository bills; private final SupplyRepository supplies; private final TenderRepository tenders;
  private final TenderService tenderService; private final BillService billService;
  public DashboardService(BillRepository b, SupplyRepository s, TenderRepository t, TenderService ts, BillService bs) { bills = b; supplies = s; tenders = t; tenderService = ts; billService = bs; }
  @Transactional(readOnly = true)
  public DashboardRes summary() {
    LocalDate today = LocalDate.now(), from = today.withDayOfMonth(1), to = today.withDayOfMonth(today.lengthOfMonth());
    List<Bill> pending = bills.search("", "PENDING", null, null, null, PageRequest.of(0, 5000)).getContent();
    BigDecimal pendAmt = pending.stream().map(b -> b.totalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    List<Bill> mb = bills.search("", "", today.getMonthValue(), today.getYear(), null, PageRequest.of(0, 5000)).getContent();
    BigDecimal billed = mb.stream().map(b -> b.totalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    BigDecimal supplied = supplies.search(null, null, from, to, PageRequest.of(0, 5000)).getContent().stream()
        .flatMap(s -> s.items.stream()).map(i -> i.quantity.multiply(i.rateApplied)).reduce(BigDecimal.ZERO, BigDecimal::add);
    List<Tender> active = tenders.search("", "ACTIVE", PageRequest.of(0, 1000)).getContent();
    List<TenderAlert> alerts = new ArrayList<>();
    for (Tender t : active) for (var i : tenderService.toRes(t).items())
      if (i.usedPercent() >= 90) alerts.add(new TenderAlert(t.tenderNo, t.hostel.name, i.productName(), i.usedPercent()));
    var recent = bills.search("", "", null, null, null, PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "billDate", "id"))).map(billService::toRes).getContent();
    return new DashboardRes(pending.size(), pendAmt, mb.size(), billed, supplied, active.size(), alerts, recent);
  }
}
