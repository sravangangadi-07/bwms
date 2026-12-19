package com.bwms.service;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import com.bwms.dto.BillDtos.*;
import com.bwms.entity.*;
import com.bwms.exception.GlobalExceptionHandler.BusinessRuleException;
import com.bwms.repository.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.*;
class BillServiceTest {
  BillRepository bills = mock(BillRepository.class); TenderRepository tenders = mock(TenderRepository.class); SupplyRepository supplies = mock(SupplyRepository.class);
  BillService service = new BillService(bills, tenders, supplies);
  Product banana; Tender tender; Hostel hostel;
  @BeforeEach void setUp() {
    hostel = new Hostel(); hostel.id = 1L; hostel.name = "Boys Hostel";
    banana = new Product(); banana.id = 10L; banana.name = "Banana"; banana.unit = "kg";
    tender = new Tender(); tender.id = 5L; tender.tenderNo = "T-001"; tender.hostel = hostel;
    when(bills.save(any(Bill.class))).thenAnswer(i -> { Bill b = i.getArgument(0); if (b.id == null) b.id = 1L; return b; });
    when(bills.existsByBillNo(anyString())).thenReturn(false);
    when(tenders.findById(5L)).thenReturn(Optional.of(tender));
  }
  Supply supply(Long id, String qty, String rate) {
    Supply s = new Supply(); s.id = id; s.tender = tender; s.hostel = hostel; s.supplyDate = LocalDate.of(2026, 3, 10);
    SupplyItem si = new SupplyItem(); si.supply = s; si.product = banana; si.quantity = new BigDecimal(qty); si.rateApplied = new BigDecimal(rate);
    s.items.add(si); return s;
  }
  Bill billWith(String billed) {
    Bill b = new Bill(); b.id = 1L; b.hostel = hostel; b.tender = tender; b.billNo = "B1"; b.billDate = LocalDate.of(2026, 3, 31);
    BillItem i = new BillItem(); i.id = 100L; i.bill = b; i.product = banana; i.billedQuantity = new BigDecimal(billed);
    i.rate = new BigDecimal("50"); i.amount = new BigDecimal("5000.00"); b.items.add(i); b.totalAmount = i.amount; return b;
  }
  @Test void amountIsQuantityTimesRate() {
    when(supplies.findAllById(List.of(1L))).thenReturn(List.of(supply(1L, "100", "50")));
    BillRes r = service.create(new BillReq(5L, LocalDate.of(2026, 3, 31), List.of(1L)));
    assertEquals(0, new BigDecimal("5000").compareTo(r.totalAmount()));
    assertEquals("PENDING", r.receiptStatus());
    assertTrue(r.billNo().startsWith("BILL/2025-26/"));
  }
  @Test void differentRatesGiveSeparateLines() {
    when(supplies.findAllById(List.of(1L, 2L))).thenReturn(List.of(supply(1L, "100", "40"), supply(2L, "50", "50")));
    BillRes r = service.create(new BillReq(5L, LocalDate.of(2026, 3, 31), List.of(1L, 2L)));
    assertEquals(2, r.items().size());
    assertEquals(0, new BigDecimal("6500").compareTo(r.totalAmount()));
  }
  @Test void alreadyBilledSupplyIsRejected() {
    Supply s = supply(1L, "10", "50"); s.billId = 9L;
    when(supplies.findAllById(List.of(1L))).thenReturn(List.of(s));
    assertThrows(BusinessRuleException.class, () -> service.create(new BillReq(5L, LocalDate.now(), List.of(1L))));
  }
  @Test void receiptNeverChangesBilledValues() {
    Bill b = billWith("100"); when(bills.findById(1L)).thenReturn(Optional.of(b));
    BillRes r = service.receipt(1L, new ReceiptReq(LocalDate.now(), "Warden", null, List.of(new ReceiptItemReq(100L, new BigDecimal("95")))));
    assertEquals("PARTIALLY_RECEIVED", r.receiptStatus());
    assertEquals(0, new BigDecimal("100").compareTo(b.items.get(0).billedQuantity));
    assertEquals(0, new BigDecimal("5000").compareTo(b.items.get(0).amount));
    assertEquals(0, new BigDecimal("5000").compareTo(b.totalAmount));
    assertEquals(0, new BigDecimal("5").compareTo(r.items().get(0).difference()));
  }
  @Test void fullReceiptMarksReceived() {
    Bill b = billWith("100"); when(bills.findById(1L)).thenReturn(Optional.of(b));
    BillRes r = service.receipt(1L, new ReceiptReq(LocalDate.now(), "Warden", null, List.of(new ReceiptItemReq(100L, new BigDecimal("100.00")))));
    assertEquals("RECEIVED", r.receiptStatus());
  }
}
