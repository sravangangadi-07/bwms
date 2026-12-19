package com.bwms.dto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
public class BillDtos {
  public record BillReq(@NotNull Long tenderId, @NotNull LocalDate billDate, @NotEmpty List<Long> supplyIds) {}
  public record MonthlyReq(@NotNull @Min(1) @Max(12) Integer month, @NotNull Integer year, List<Long> tenderIds) {}
  public record ReceiptItemReq(@NotNull Long billItemId, @NotNull @DecimalMin("0") BigDecimal receivedQuantity) {}
  public record ReceiptReq(@NotNull LocalDate receivedDate, String receiverName, String remarks, @NotEmpty @Valid List<ReceiptItemReq> items) {}
  public record BillItemRes(Long id, String productName, String unit, BigDecimal billedQuantity, BigDecimal rate, BigDecimal amount, BigDecimal receivedQuantity, BigDecimal difference) {}
  public record BillRes(Long id, String billNo, LocalDate billDate, Long hostelId, String hostelName, Long tenderId, String tenderNo, BigDecimal totalAmount, String receiptStatus, LocalDate receivedDate, String receiverName, String receiptRemarks, List<BillItemRes> items) {}
  public record SupplySummary(Long id, LocalDate supplyDate, String items, BigDecimal total) {}
  public record MonthlyResult(List<String> created, List<String> skipped) {}
}
