package com.bwms.dto;
import com.bwms.dto.BillDtos.BillRes;
import java.math.BigDecimal;
import java.util.List;
public class ReportDtos {
  public record ReportTable(String title, List<String> headers, List<List<String>> rows, List<String> totals) {}
  public record TenderAlert(String tenderNo, String hostelName, String product, double percent) {}
  public record DashboardRes(long pendingCount, BigDecimal pendingAmount, long monthBillCount, BigDecimal monthBilled, BigDecimal monthSupplied,
                             long activeTenders, List<TenderAlert> alerts, List<BillRes> recentBills) {}
}
