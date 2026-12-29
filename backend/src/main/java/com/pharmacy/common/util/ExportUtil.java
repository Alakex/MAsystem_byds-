package com.pharmacy.common.util;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.pharmacy.common.exception.BusinessException;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 报表导出工具: 支持 Excel(xlsx) 与 PDF 两种格式
 * <p>
 * PDF 需要中文字体, 优先使用随程序打包的 fonts/simhei.ttf, 其次回退到操作系统自带中文字体。
 */
public class ExportUtil {

    public static final String FORMAT_EXCEL = "xlsx";
    public static final String FORMAT_PDF = "pdf";

    /** classpath 字体(优先) + 系统字体(回退) */
    private static final String[] FONT_CANDIDATES = {
            "/fonts/simhei.ttf",
            "C:/Windows/Fonts/simhei.ttf",
            "C:/Windows/Fonts/simsun.ttc,0",
            "/usr/share/fonts/truetype/wqy/wqy-zenhei.ttc,0"
    };

    private ExportUtil() {
    }

    public static boolean isPdf(String format) {
        return FORMAT_PDF.equalsIgnoreCase(format);
    }

    /**
     * 统一入口: 根据 format 输出 Excel 或 PDF
     *
     * @param fileName 不带扩展名的文件名
     * @param title    报表标题
     * @param subtitle 副标题(筛选条件、统计口径等, 可为空)
     */
    public static void export(HttpServletResponse response, String format, String fileName, String title,
                              String subtitle, String[] headers, List<Object[]> rows) {
        if (isPdf(format)) {
            writePdf(response, fileName, title, subtitle, headers, rows);
        } else {
            writeExcel(response, fileName, title, subtitle, headers, rows);
        }
    }

    // ==================== Excel ====================

    public static void writeExcel(HttpServletResponse response, String fileName, String title, String subtitle,
                                  String[] headers, List<Object[]> rows) {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet(safeSheetName(title));
            int colCount = Math.max(1, headers.length);

            CellStyle titleStyle = wb.createCellStyle();
            org.apache.poi.ss.usermodel.Font titleFont = wb.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 15);
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);
            titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            CellStyle headStyle = wb.createCellStyle();
            org.apache.poi.ss.usermodel.Font headFont = wb.createFont();
            headFont.setBold(true);
            headStyle.setFont(headFont);
            headStyle.setAlignment(HorizontalAlignment.CENTER);
            headStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            headStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headStyle.setBorderBottom(BorderStyle.THIN);
            headStyle.setBorderTop(BorderStyle.THIN);
            headStyle.setBorderLeft(BorderStyle.THIN);
            headStyle.setBorderRight(BorderStyle.THIN);

            CellStyle bodyStyle = wb.createCellStyle();
            bodyStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            bodyStyle.setBorderBottom(BorderStyle.THIN);
            bodyStyle.setBorderTop(BorderStyle.THIN);
            bodyStyle.setBorderLeft(BorderStyle.THIN);
            bodyStyle.setBorderRight(BorderStyle.THIN);

            int rowIndex = 0;
            Row titleRow = sheet.createRow(rowIndex++);
            titleRow.setHeightInPoints(26);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue(title);
            titleCell.setCellStyle(titleStyle);
            if (colCount > 1) {
                sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, colCount - 1));
            }

            boolean hasSubtitle = subtitle != null && !subtitle.isEmpty();
            if (hasSubtitle) {
                Row subRow = sheet.createRow(rowIndex++);
                subRow.createCell(0).setCellValue(subtitle);
                if (colCount > 1) {
                    sheet.addMergedRegion(new CellRangeAddress(rowIndex - 1, rowIndex - 1, 0, colCount - 1));
                }
            }

            Row headRow = sheet.createRow(rowIndex++);
            headRow.setHeightInPoints(20);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headStyle);
            }

            for (Object[] data : rows) {
                Row row = sheet.createRow(rowIndex++);
                for (int i = 0; i < headers.length; i++) {
                    Object value = i < data.length ? data[i] : null;
                    Cell cell = row.createCell(i);
                    cell.setCellStyle(bodyStyle);
                    if (value == null) {
                        cell.setCellValue("");
                    } else if (value instanceof BigDecimal) {
                        cell.setCellValue(((BigDecimal) value).doubleValue());
                    } else if (value instanceof Number) {
                        cell.setCellValue(((Number) value).doubleValue());
                    } else {
                        cell.setCellValue(String.valueOf(value));
                    }
                }
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.setColumnWidth(i, 16 * 256);
            }
            sheet.createFreezePane(0, hasSubtitle ? 3 : 2);

            OutputStream out = prepareResponse(response, fileName, FORMAT_EXCEL,
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            wb.write(out);
            out.flush();
        } catch (IOException e) {
            throw new BusinessException("导出 Excel 失败: " + e.getMessage());
        }
    }

    // ==================== PDF ====================

    public static void writePdf(HttpServletResponse response, String fileName, String title, String subtitle,
                                String[] headers, List<Object[]> rows) {
        Document document = new Document(PageSize.A4.rotate(), 28, 28, 30, 28);
        OutputStream out = prepareResponse(response, fileName, FORMAT_PDF, "application/pdf");
        try {
            PdfWriter.getInstance(document, out);
            document.open();
            BaseFont baseFont = loadBaseFont();
            Font titleFont = new Font(baseFont, 18, Font.BOLD);
            Font subFont = new Font(baseFont, 9, Font.NORMAL, new Color(90, 90, 90));
            Font headFont = new Font(baseFont, 9, Font.BOLD);
            Font bodyFont = new Font(baseFont, 8, Font.NORMAL);

            Paragraph titleParagraph = new Paragraph(title, titleFont);
            titleParagraph.setAlignment(Element.ALIGN_CENTER);
            titleParagraph.setSpacingAfter(6f);
            document.add(titleParagraph);

            if (subtitle != null && !subtitle.isEmpty()) {
                Paragraph sub = new Paragraph(subtitle, subFont);
                sub.setAlignment(Element.ALIGN_CENTER);
                sub.setSpacingAfter(10f);
                document.add(sub);
            }

            int colCount = Math.max(1, headers.length);
            PdfPTable table = new PdfPTable(colCount);
            table.setWidthPercentage(100);
            if (colCount > 3) {
                float[] widths = new float[colCount];
                for (int i = 0; i < colCount; i++) {
                    widths[i] = 1f;
                }
                widths[0] = 1.8f;
                table.setWidths(widths);
            }

            for (String header : headers) {
                table.addCell(pdfCell(header, headFont, new Color(235, 238, 242)));
            }
            for (Object[] data : rows) {
                for (int i = 0; i < colCount; i++) {
                    Object value = i < data.length ? data[i] : null;
                    table.addCell(pdfCell(value == null ? "" : String.valueOf(value), bodyFont, null));
                }
            }
            document.add(table);

            Paragraph footer = new Paragraph("共 " + rows.size() + " 条记录    导出时间: "
                    + LocalDateTime.now().withNano(0).toString().replace('T', ' '), subFont);
            footer.setSpacingBefore(10f);
            document.add(footer);
        } catch (DocumentException e) {
            throw new BusinessException("导出 PDF 失败: " + e.getMessage());
        } finally {
            document.close();
            try {
                out.flush();
            } catch (IOException ignored) {
                // 流已关闭
            }
        }
    }

    private static PdfPCell pdfCell(String text, Font font, Color background) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(4f);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBorderWidth(0.5f);
        if (background != null) {
            cell.setBackgroundColor(background);
        }
        return cell;
    }

    private static BaseFont loadBaseFont() {
        for (String candidate : FONT_CANDIDATES) {
            try {
                if (candidate.startsWith("/")) {
                    try (InputStream in = ExportUtil.class.getResourceAsStream(candidate)) {
                        if (in != null) {
                            byte[] bytes = in.readAllBytes();
                            return BaseFont.createFont(candidate.substring(1), BaseFont.IDENTITY_H,
                                    BaseFont.EMBEDDED, true, bytes, null);
                        }
                    }
                } else if (new File(candidate.split(",")[0]).exists()) {
                    return BaseFont.createFont(candidate, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
                }
            } catch (Exception ignored) {
                // 尝试下一个候选字体
            }
        }
        throw new BusinessException("未找到可用的中文字体, 无法生成 PDF, 请改用 Excel 导出");
    }

    // ==================== 公共辅助 ====================

    private static OutputStream prepareResponse(HttpServletResponse response, String fileName, String format,
                                                String contentType) {
        try {
            String fullName = fileName + "." + format;
            String encoded = URLEncoder.encode(fullName, StandardCharsets.UTF_8).replace("+", "%20");
            response.reset();
            response.setContentType(contentType);
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Content-Disposition",
                    "attachment; filename=\"" + encoded + "\"; filename*=UTF-8''" + encoded);
            response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
            return response.getOutputStream();
        } catch (IOException e) {
            throw new BusinessException("导出失败: " + e.getMessage());
        }
    }

    private static String safeSheetName(String title) {
        String name = title == null ? "数据" : title.replaceAll("[\\\\/*\\[\\]:?]", "");
        return name.length() > 28 ? name.substring(0, 28) : name;
    }

    /** 生成筛选条件说明文字, 参数为 键值对 */
    public static String condition(String... pairs) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            if (pairs[i + 1] != null && !pairs[i + 1].isEmpty()) {
                if (sb.length() > 0) {
                    sb.append("    ");
                }
                sb.append(pairs[i]).append(": ").append(pairs[i + 1]);
            }
        }
        sb.append(sb.length() > 0 ? "    " : "").append("导出日期: ").append(LocalDate.now());
        return sb.toString();
    }
}
