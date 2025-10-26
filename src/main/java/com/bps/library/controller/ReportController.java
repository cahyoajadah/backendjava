package com.bps.library.controller;

import com.bps.library.dto.response.ApiResponse;
import com.bps.library.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Analisis dan Laporan", description = "API untuk laporan dan analitik sistem")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/statistics")
    @Operation(summary = "Statistik sistem", description = "Melihat statistik umum sistem perpustakaan")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSystemStatistics() {
        Map<String, Object> response = reportService.getSystemStatistics();
        return ResponseEntity.ok(
                ApiResponse.success("Statistik sistem berhasil diambil", response)
        );
    }

    @GetMapping("/activity")
    @Operation(summary = "Laporan aktivitas", description = "Laporan aktivitas sistem dalam periode tertentu")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getActivityReport(
            @RequestParam(defaultValue = "30") int days) {
        Map<String, Object> response = reportService.getActivityReport(days);
        return ResponseEntity.ok(
                ApiResponse.success("Laporan aktivitas berhasil diambil", response)
        );
    }

    @GetMapping("/unit/{unitKerja}")
    @Operation(summary = "Statistik unit kerja", description = "Statistik aktivitas per unit kerja")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUnitStatistics(
            @PathVariable String unitKerja) {
        Map<String, Object> response = reportService.getUnitStatistics(unitKerja);
        return ResponseEntity.ok(
                ApiResponse.success("Statistik unit berhasil diambil", response)
        );
    }

    @GetMapping("/top-literatures")
    @Operation(summary = "Top literatur", description = "Literatur paling banyak diakses")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTopLiteratures(
            @RequestParam(defaultValue = "10") int limit) {
        Map<String, Object> response = reportService.getTopLiteratures(limit);
        return ResponseEntity.ok(
                ApiResponse.success("Top literatur berhasil diambil", response)
        );
    }
}