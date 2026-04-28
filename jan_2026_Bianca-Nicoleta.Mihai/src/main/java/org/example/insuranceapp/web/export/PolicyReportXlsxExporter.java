package org.example.insuranceapp.web.export;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.error.ErrorCode;
import org.example.insuranceapp.error.ErrorModel;
import org.example.insuranceapp.web.dto.reports.PolicyReportRowDTO;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Slf4j
public final class PolicyReportXlsxExporter {

    private PolicyReportXlsxExporter() {
    }

    public static byte[] exportMultiSheet(Map<String, List<PolicyReportRowDTO>> sheets) {
        if (sheets == null) {
            throw new BusinessException(List.of(new ErrorModel(ErrorCode.REPORT_EXPORT_FAILED)));
        }

        try (Workbook wb = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            CellStyle headerStyle = headerStyle(wb);
            CellStyle moneyStyle = moneyStyle(wb);
            CellStyle intStyle = intStyle(wb);

            for (Map.Entry<String, List<PolicyReportRowDTO>> entry : sheets.entrySet()) {
                String sheetName = safeSheetName(entry.getKey());
                List<PolicyReportRowDTO> rows = entry.getValue();

                writeSheet(wb, sheetName, rows, headerStyle, moneyStyle, intStyle);
            }

            wb.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            log.error("XLSX export failed", e);
            throw new BusinessException(List.of(new ErrorModel(ErrorCode.REPORT_EXPORT_FAILED)));
        }
    }

    private static void writeSheet(
            Workbook wb,
            String sheetName,
            List<PolicyReportRowDTO> rows,
            CellStyle headerStyle,
            CellStyle moneyStyle,
            CellStyle intStyle
    ) {
        Sheet sheet = wb.createSheet(sheetName);

        String[] headers = {
                "Group Key",
                "Group Label",
                "Currency",
                "Policy Count",
                "Total Final Premium",
                "Total Final Premium (Base)"
        };

        Row header = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell c = header.createCell(i);
            c.setCellValue(headers[i]);
            c.setCellStyle(headerStyle);
        }

        int r = 1;
        for (PolicyReportRowDTO dto : rows) {
            Row row = sheet.createRow(r++);

            Cell groupKeyCell = row.createCell(0);
            if (dto.groupKey() != null) {
                groupKeyCell.setCellValue(dto.groupKey());
                groupKeyCell.setCellStyle(intStyle);
            } else {
                groupKeyCell.setCellValue("");
            }

            row.createCell(1).setCellValue(nullToEmpty(dto.groupLabel()));
            row.createCell(2).setCellValue(nullToEmpty(dto.currencyCode()));

            Cell countCell = row.createCell(3);
            countCell.setCellValue(dto.policyCount() == null ? 0 : dto.policyCount());
            countCell.setCellStyle(intStyle);

            Cell premiumCell = row.createCell(4);
            premiumCell.setCellValue(bdToDouble(dto.totalFinalPremium()));
            premiumCell.setCellStyle(moneyStyle);

            Cell premiumBaseCell = row.createCell(5);
            premiumBaseCell.setCellValue(bdToDouble(dto.totalFinalPremiumInBaseCurrency()));
            premiumBaseCell.setCellStyle(moneyStyle);
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private static double bdToDouble(BigDecimal v) {
        return v == null ? 0.0d : v.doubleValue();
    }

    private static String safeSheetName(String name) {
        if (name == null || name.isBlank()) return "Report";
        String cleaned = name.replaceAll("[\\[\\]\\:\\*\\?/\\\\]", " ");
        return cleaned.length() > 31 ? cleaned.substring(0, 31) : cleaned;
    }

    private static CellStyle headerStyle(Workbook wb) {
        Font font = wb.createFont();
        font.setBold(true);

        CellStyle st = wb.createCellStyle();
        st.setFont(font);
        st.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        st.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        st.setBorderBottom(BorderStyle.THIN);
        st.setBorderTop(BorderStyle.THIN);
        st.setBorderLeft(BorderStyle.THIN);
        st.setBorderRight(BorderStyle.THIN);
        return st;
    }

    private static CellStyle moneyStyle(Workbook wb) {
        CellStyle st = wb.createCellStyle();
        DataFormat df = wb.createDataFormat();
        st.setDataFormat(df.getFormat("#,##0.00"));
        return st;
    }

    private static CellStyle intStyle(Workbook wb) {
        CellStyle st = wb.createCellStyle();
        DataFormat df = wb.createDataFormat();
        st.setDataFormat(df.getFormat("0"));
        return st;
    }
}