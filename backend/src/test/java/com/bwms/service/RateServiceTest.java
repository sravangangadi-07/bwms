package com.bwms.service;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import com.bwms.dto.OpsDtos.RateReq;
import com.bwms.entity.*;
import com.bwms.exception.GlobalExceptionHandler.BusinessRuleException;
import com.bwms.repository.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.*;
class RateServiceTest {
  RateRepository repo = mock(RateRepository.class); ProductRepository products = mock(ProductRepository.class); TenderRepository tenders = mock(TenderRepository.class);
  RateService service = new RateService(repo, products, tenders);
  Product banana;
  @BeforeEach void setUp() {
    banana = new Product(); banana.id = 10L; banana.name = "Banana";
    when(products.findById(10L)).thenReturn(Optional.of(banana));
    when(repo.save(any(RateHistory.class))).thenAnswer(i -> { RateHistory r = i.getArgument(0); if (r.id == null) r.id = 1L; return r; });
  }
  RateHistory rate(String v, LocalDate from) { RateHistory r = new RateHistory(); r.product = banana; r.rate = new BigDecimal(v); r.effectiveFrom = from; return r; }
  @Test void newRateClosesOldRateAndKeepsHistory() {
    RateHistory old = rate("40", LocalDate.of(2026, 1, 1));
    when(repo.findFirstByProductIdAndTenderIsNullAndEffectiveToIsNull(10L)).thenReturn(old);
    service.set(new RateReq(10L, null, new BigDecimal("50"), LocalDate.of(2026, 6, 1)));
    assertEquals(LocalDate.of(2026, 5, 31), old.effectiveTo);
    assertEquals(0, new BigDecimal("40").compareTo(old.rate));
    verify(repo, times(2)).save(any(RateHistory.class));
  }
  @Test void newRateMustStartAfterCurrentRate() {
    when(repo.findFirstByProductIdAndTenderIsNullAndEffectiveToIsNull(10L)).thenReturn(rate("40", LocalDate.of(2026, 6, 1)));
    assertThrows(BusinessRuleException.class, () -> service.set(new RateReq(10L, null, new BigDecimal("50"), LocalDate.of(2026, 6, 1))));
  }
  @Test void tenderRateBeatsGeneralRate() {
    LocalDate d = LocalDate.of(2026, 3, 10);
    when(repo.findApplicable(10L, 5L, d)).thenReturn(List.of(rate("60", LocalDate.of(2026, 1, 1))));
    when(repo.findApplicableGeneral(10L, d)).thenReturn(List.of(rate("50", LocalDate.of(2026, 1, 1))));
    assertEquals(0, new BigDecimal("60").compareTo(service.applicableRate(10L, 5L, d)));
  }
  @Test void fallsBackToGeneralRateOrNull() {
    LocalDate d = LocalDate.of(2026, 3, 10);
    when(repo.findApplicable(10L, 5L, d)).thenReturn(List.of());
    when(repo.findApplicableGeneral(10L, d)).thenReturn(List.of(rate("50", LocalDate.of(2026, 1, 1))));
    assertEquals(0, new BigDecimal("50").compareTo(service.applicableRate(10L, 5L, d)));
    when(repo.findApplicableGeneral(10L, d)).thenReturn(List.of());
    assertNull(service.applicableRate(10L, 5L, d));
  }
}
