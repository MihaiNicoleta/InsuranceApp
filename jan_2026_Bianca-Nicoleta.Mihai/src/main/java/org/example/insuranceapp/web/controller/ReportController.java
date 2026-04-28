package org.example.insuranceapp.web.controller;

import lombok.RequiredArgsConstructor;
import org.example.insuranceapp.domain.enums.BuildingType;
import org.example.insuranceapp.domain.enums.PolicyStatus;
import org.example.insuranceapp.service.IPolicyReportService;
import org.example.insuranceapp.web.dto.reports.PolicyReportFilter;
import org.example.insuranceapp.web.dto.reports.PolicyReportRowDTO;
import org.example.insuranceapp.web.export.PolicyReportXlsxExporter;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/reports")
@RequiredArgsConstructor
public class ReportController {

    private static final String XLSX_MEDIA_TYPE =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    private final IPolicyReportService reportService;

    @GetMapping("/policies-by-country")
    public ResponseEntity<List<PolicyReportRowDTO>> policiesByCountry(
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(value = "status", required = false) PolicyStatus status,
            @RequestParam(value = "currency", required = false) String currencyCode,
            @RequestParam(value = "buildingType", required = false) BuildingType buildingType
    ) {
        PolicyReportFilter filter = toFilter(from, to, status, currencyCode, buildingType);
        return ResponseEntity.ok(reportService.policiesByCountry(filter));
    }

    @GetMapping("/policies-by-county")
    public ResponseEntity<List<PolicyReportRowDTO>> policiesByCounty(
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(value = "status", required = false) PolicyStatus status,
            @RequestParam(value = "currency", required = false) String currencyCode,
            @RequestParam(value = "buildingType", required = false) BuildingType buildingType
    ) {
        PolicyReportFilter filter = toFilter(from, to, status, currencyCode, buildingType);
        return ResponseEntity.ok(reportService.policiesByCounty(filter));
    }

    @GetMapping("/policies-by-city")
    public ResponseEntity<List<PolicyReportRowDTO>> policiesByCity(
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(value = "status", required = false) PolicyStatus status,
            @RequestParam(value = "currency", required = false) String currencyCode,
            @RequestParam(value = "buildingType", required = false) BuildingType buildingType
    ) {
        PolicyReportFilter filter = toFilter(from, to, status, currencyCode, buildingType);
        return ResponseEntity.ok(reportService.policiesByCity(filter));
    }

    @GetMapping("/policies-by-broker")
    public ResponseEntity<List<PolicyReportRowDTO>> policiesByBroker(
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(value = "status", required = false) PolicyStatus status,
            @RequestParam(value = "currency", required = false) String currencyCode,
            @RequestParam(value = "buildingType", required = false) BuildingType buildingType
    ) {
        PolicyReportFilter filter = toFilter(from, to, status, currencyCode, buildingType);
        return ResponseEntity.ok(reportService.policiesByBroker(filter));
    }


    @GetMapping(value = "/policies-by-country.xlsx", produces = XLSX_MEDIA_TYPE)
    public ResponseEntity<byte[]> policiesByCountryXlsx(
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(value = "status", required = false) PolicyStatus status,
            @RequestParam(value = "currency", required = false) String currencyCode,
            @RequestParam(value = "buildingType", required = false) BuildingType buildingType
    ) {
        PolicyReportFilter filter = toFilter(from, to, status, currencyCode, buildingType);

        Map<String, List<PolicyReportRowDTO>> sheets = new LinkedHashMap<>();
        sheets.put("By Country", reportService.policiesByCountry(filter));

        byte[] xlsx = PolicyReportXlsxExporter.exportMultiSheet(sheets);
        String filename = "policies-report_ByCountry_" + from + "_to_" + to + ".xlsx";

        return xlsxResponse(xlsx, filename);
    }

    @GetMapping(value = "/policies-by-county.xlsx", produces = XLSX_MEDIA_TYPE)
    public ResponseEntity<byte[]> policiesByCountyXlsx(
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(value = "status", required = false) PolicyStatus status,
            @RequestParam(value = "currency", required = false) String currencyCode,
            @RequestParam(value = "buildingType", required = false) BuildingType buildingType
    ) {
        PolicyReportFilter filter = toFilter(from, to, status, currencyCode, buildingType);

        Map<String, List<PolicyReportRowDTO>> sheets = new LinkedHashMap<>();
        sheets.put("By County", reportService.policiesByCounty(filter));

        byte[] xlsx = PolicyReportXlsxExporter.exportMultiSheet(sheets);
        String filename = "policies-report_ByCounty_" + from + "_to_" + to + ".xlsx";

        return xlsxResponse(xlsx, filename);
    }

    @GetMapping(value = "/policies-by-city.xlsx", produces = XLSX_MEDIA_TYPE)
    public ResponseEntity<byte[]> policiesByCityXlsx(
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(value = "status", required = false) PolicyStatus status,
            @RequestParam(value = "currency", required = false) String currencyCode,
            @RequestParam(value = "buildingType", required = false) BuildingType buildingType
    ) {
        PolicyReportFilter filter = toFilter(from, to, status, currencyCode, buildingType);

        Map<String, List<PolicyReportRowDTO>> sheets = new LinkedHashMap<>();
        sheets.put("By City", reportService.policiesByCity(filter));

        byte[] xlsx = PolicyReportXlsxExporter.exportMultiSheet(sheets);
        String filename = "policies-report_ByCity_" + from + "_to_" + to + ".xlsx";

        return xlsxResponse(xlsx, filename);
    }

    @GetMapping(value = "/policies-by-broker.xlsx", produces = XLSX_MEDIA_TYPE)
    public ResponseEntity<byte[]> policiesByBrokerXlsx(
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(value = "status", required = false) PolicyStatus status,
            @RequestParam(value = "currency", required = false) String currencyCode,
            @RequestParam(value = "buildingType", required = false) BuildingType buildingType
    ) {
        PolicyReportFilter filter = toFilter(from, to, status, currencyCode, buildingType);

        Map<String, List<PolicyReportRowDTO>> sheets = new LinkedHashMap<>();
        sheets.put("By Broker", reportService.policiesByBroker(filter));

        byte[] xlsx = PolicyReportXlsxExporter.exportMultiSheet(sheets);
        String filename = "policies-report_ByBroker_" + from + "_to_" + to + ".xlsx";

        return xlsxResponse(xlsx, filename);
    }


    @GetMapping(value = "/policies-export.xlsx", produces = XLSX_MEDIA_TYPE)
    public ResponseEntity<byte[]> policiesExportAllXlsx(
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(value = "status", required = false) PolicyStatus status,
            @RequestParam(value = "currency", required = false) String currencyCode,
            @RequestParam(value = "buildingType", required = false) BuildingType buildingType
    ) {
        PolicyReportFilter filter = toFilter(from, to, status, currencyCode, buildingType);

        Map<String, List<PolicyReportRowDTO>> sheets = new LinkedHashMap<>();
        sheets.put("By Country", reportService.policiesByCountry(filter));
        sheets.put("By County", reportService.policiesByCounty(filter));
        sheets.put("By City", reportService.policiesByCity(filter));
        sheets.put("By Broker", reportService.policiesByBroker(filter));

        byte[] xlsx = PolicyReportXlsxExporter.exportMultiSheet(sheets);
        String filename = "policies-report_ALL_" + from + "_to_" + to + ".xlsx";

        return xlsxResponse(xlsx, filename);
    }

    // ================= helpers =================

    private PolicyReportFilter toFilter(LocalDate from, LocalDate to, PolicyStatus status, String currencyCode, BuildingType buildingType) {
        return new PolicyReportFilter(from, to, status, currencyCode, buildingType);
    }

    private ResponseEntity<byte[]> xlsxResponse(byte[] xlsx, String filename) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType(XLSX_MEDIA_TYPE))
                .body(xlsx);
    }
}