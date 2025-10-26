package com.bps.library.controller;
import com.bps.library.dto.response.ApiResponse;
import com.bps.library.entity.AuditLog;
import com.bps.library.service.AuditLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/audit-logs")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Audit Log", description = "API untuk melihat log aktivitas sistem")
public class AuditLogController {

    private final AuditLogService auditLogService;

    @GetMapping
    @Operation(summary = "Lihat semua log", description = "Hanya admin yang dapat melihat semua log aktivitas")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getAllLogs() {
        List<AuditLog> response = auditLogService.getAllLogs();
        return ResponseEntity.ok(
                ApiResponse.success("Daftar log berhasil diambil", response)
        );
    }

    @GetMapping("/recent")
    @Operation(summary = "Lihat log terbaru", description = "Melihat log aktivitas dalam beberapa hari terakhir")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getRecentLogs(
            @RequestParam(defaultValue = "7") int days) {
        List<AuditLog> response = auditLogService.getRecentLogs(days);
        return ResponseEntity.ok(
                ApiResponse.success("Log terbaru berhasil diambil", response)
        );
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Lihat log by user", description = "Melihat aktivitas user tertentu")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getLogsByUser(@PathVariable Long userId) {
        List<AuditLog> response = auditLogService.getLogsByUser(userId);
        return ResponseEntity.ok(
                ApiResponse.success("Log user berhasil diambil", response)
        );
    }

    @GetMapping("/entity/{entityType}/{entityId}")
    @Operation(summary = "Lihat log by entity", description = "Melihat riwayat perubahan entitas tertentu")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getLogsByEntity(
            @PathVariable String entityType,
            @PathVariable Long entityId) {
        List<AuditLog> response = auditLogService.getLogsByEntity(entityType, entityId);
        return ResponseEntity.ok(
                ApiResponse.success("Log entity berhasil diambil", response)
        );
    }
}
