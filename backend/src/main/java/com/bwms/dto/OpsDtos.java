package com.bwms.dto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
public class OpsDtos {
  public record ItemReq(@NotNull Long productId, @NotNull @DecimalMin("0.01") BigDecimal quantity) {}
  public record TenderReq(@NotBlank String tenderNo, @NotNull Long hostelId, @NotNull LocalDate startDate, @NotNull LocalDate endDate, String status, @NotEmpty @Valid List<ItemReq> items) {}
  public record TenderItemRes(Long productId, String productName, String unit, BigDecimal tenderQuantity, BigDecimal suppliedQuantity, double usedPercent) {}
  public record TenderRes(Long id, String tenderNo, Long hostelId, String hostelName, LocalDate startDate, LocalDate endDate, String status, List<TenderItemRes> items) {}
  public record RateReq(@NotNull Long productId, Long tenderId, @NotNull @DecimalMin("0.00") BigDecimal rate, @NotNull LocalDate effectiveFrom) {}
  public record RateRes(Long id, Long productId, String productName, Long tenderId, String tenderNo, BigDecimal rate, LocalDate effectiveFrom, LocalDate effectiveTo) {}
  public record SupplyReq(@NotNull Long tenderId, @NotNull LocalDate supplyDate, String notes, @NotEmpty @Valid List<ItemReq> items) {}
  public record SupplyItemRes(String productName, String unit, BigDecimal quantity, BigDecimal rate, BigDecimal amount) {}
  public record SupplyRes(Long id, Long tenderId, String tenderNo, String hostelName, LocalDate supplyDate, String notes, List<SupplyItemRes> items, BigDecimal totalAmount, List<String> warnings) {}
}
