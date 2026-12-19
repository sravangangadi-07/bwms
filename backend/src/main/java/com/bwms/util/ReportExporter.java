package com.bwms.util;
import com.bwms.dto.ReportDtos.ReportTable;
import com.lowagie.text.Document;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
public class ReportExporter {
  public static byte[] excel(ReportTable t) throws Exception {
    try (XSSFWorkbook wb = new XSSFWorkbook(); ByteArrayOutputStream o = new ByteArrayOutputStream()) {
      Sheet s = wb.createSheet("Report"); int r = 0;
      s.createRow(r++).createCell(0).setCellValue(t.title()); r++;
      CellStyle bold = wb.createCellStyle(); org.apache.poi.ss.usermodel.Font f = wb.createFont(); f.setBold(true); bold.setFont(f);
      Row h = s.createRow(r++);
      for (int i = 0; i < t.headers().size(); i++) { Cell c = h.createCell(i); c.setCellValue(t.headers().get(i)); c.setCellStyle(bold); }
      for (List<String> row : t.rows()) { Row x = s.createRow(r++); for (int i = 0; i < row.size(); i++) x.createCell(i).setCellValue(row.get(i)); }
      if (t.totals() != null) { Row x = s.createRow(r); for (int i = 0; i < t.totals().size(); i++) { Cell c = x.createCell(i); c.setCellValue(t.totals().get(i)); c.setCellStyle(bold); } }
      for (int i = 0; i < t.headers().size(); i++) s.setColumnWidth(i, 20 * 256);
      wb.write(o); return o.toByteArray();
    }
  }
  public static byte[] pdf(ReportTable t) throws Exception {
    ByteArrayOutputStream o = new ByteArrayOutputStream();
    Document d = new Document(PageSize.A4.rotate(), 30, 30, 30, 30);
    PdfWriter.getInstance(d, o); d.open();
    d.add(new Paragraph(t.title(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14))); d.add(new Paragraph(" "));
    PdfPTable tb = new PdfPTable(t.headers().size()); tb.setWidthPercentage(100);
    com.lowagie.text.Font hf = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9), cf = FontFactory.getFont(FontFactory.HELVETICA, 9);
    for (String h : t.headers()) tb.addCell(new PdfPCell(new Phrase(h, hf)));
    for (List<String> row : t.rows()) for (String c : row) tb.addCell(new PdfPCell(new Phrase(c, cf)));
    if (t.totals() != null) for (String c : t.totals()) tb.addCell(new PdfPCell(new Phrase(c, hf)));
    d.add(tb); d.close(); return o.toByteArray();
  }
}
