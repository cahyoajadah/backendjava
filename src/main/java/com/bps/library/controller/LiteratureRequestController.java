package com.bps.library.controller;

import com.bps.library.dto.request.LiteratureRequestProcessRequest;
import com.bps.library.dto.request.NewLiteratureRequest;
import com.bps.library.dto.response.ApiResponse;
import com.bps.library.dto.response.LiteratureRequestResponse;
import com.bps.library.service.LiteratureRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/literature-requests")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Manajemen Permintaan Literatur", description = "API untuk permintaan literatur baru")
public class LiteratureRequestController {

    private final LiteratureRequestService requestService;

    @PostMapping
    @Operation(summary = "Ajukan permintaan literatur", description = "Pegawai mengajukan permintaan literatur baru")
    public ResponseEntity<ApiResponse<LiteratureRequestResponse>> createRequest(
            @Valid @RequestBody NewLiteratureRequest request,
            HttpServletRequest httpRequest) {
        LiteratureRequestResponse response = requestService.createRequest(request, httpRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success("Permintaan literatur berhasil diajukan", response)
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Lihat detail permintaan", description = "Melihat detail permintaan literatur berdasarkan ID")
    public ResponseEntity<ApiResponse<LiteratureRequestResponse>> getRequestById(@PathVariable Long id) {
        LiteratureRequestResponse response = requestService.getRequestById(id);
        return ResponseEntity.ok(
                ApiResponse.success("Permintaan berhasil diambil", response)
        );
    }

    @GetMapping("/my-requests")
    @Operation(summary = "Lihat permintaan saya", description = "Melihat riwayat permintaan user yang sedang login")
    public ResponseEntity<ApiResponse<List<LiteratureRequestResponse>>> getMyRequests() {
        List<LiteratureRequestResponse> response = requestService.getMyRequests();
        return ResponseEntity.ok(
                ApiResponse.success("Daftar permintaan berhasil diambil", response)
        );
    }

    @GetMapping
    @Operation(summary = "Lihat semua permintaan", description = "Admin dan petugas dapat melihat semua permintaan")
    public ResponseEntity<ApiResponse<List<LiteratureRequestResponse>>> getAllRequests() {
        List<LiteratureRequestResponse> response = requestService.getAllRequests();
        return ResponseEntity.ok(
                ApiResponse.success("Daftar permintaan berhasil diambil", response)
        );
    }

    @GetMapping("/pending")
    @Operation(summary = "Lihat permintaan pending", description = "Admin dan petugas melihat permintaan yang perlu diproses")
    public ResponseEntity<ApiResponse<List<LiteratureRequestResponse>>> getPendingRequests() {
        List<LiteratureRequestResponse> response = requestService.getPendingRequests();
        return ResponseEntity.ok(
                ApiResponse.success("Daftar permintaan pending berhasil diambil", response)
        );
    }

    @PutMapping("/{id}/process")
    @Operation(summary = "Proses permintaan", description = "Setujui atau tolak permintaan literatur")
    public ResponseEntity<ApiResponse<LiteratureRequestResponse>> processRequest(
            @PathVariable Long id,
            @Valid @RequestBody LiteratureRequestProcessRequest request,
            HttpServletRequest httpRequest) {
        LiteratureRequestResponse response = requestService.processRequest(id, request, httpRequest);
        return ResponseEntity.ok(
                ApiResponse.success("Permintaan berhasil diproses", response)
        );
    }
}
