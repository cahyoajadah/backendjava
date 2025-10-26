package com.bps.library.controller;

import com.bps.library.dto.request.BorrowingCreateRequest;
import com.bps.library.dto.request.BorrowingProcessRequest;
import com.bps.library.dto.response.ApiResponse;
import com.bps.library.dto.response.BorrowingResponse;
import com.bps.library.service.BorrowingService;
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
@RequestMapping("/api/borrowings")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Manajemen Peminjaman", description = "API untuk manajemen peminjaman dokumen")
public class BorrowingController {

    private final BorrowingService borrowingService;

    @PostMapping
    @Operation(summary = "Ajukan peminjaman", description = "Pegawai mengajukan peminjaman dokumen")
    public ResponseEntity<ApiResponse<BorrowingResponse>> createBorrowing(
            @Valid @RequestBody BorrowingCreateRequest request,
            HttpServletRequest httpRequest) {
        BorrowingResponse response = borrowingService.createBorrowing(request, httpRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success("Peminjaman berhasil diajukan", response)
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Lihat detail peminjaman", description = "Melihat detail peminjaman berdasarkan ID")
    public ResponseEntity<ApiResponse<BorrowingResponse>> getBorrowingById(@PathVariable Long id) {
        BorrowingResponse response = borrowingService.getBorrowingById(id);
        return ResponseEntity.ok(
                ApiResponse.success("Peminjaman berhasil diambil", response)
        );
    }

    @GetMapping("/my-borrowings")
    @Operation(summary = "Lihat peminjaman saya", description = "Melihat riwayat peminjaman user yang sedang login")
    public ResponseEntity<ApiResponse<List<BorrowingResponse>>> getMyBorrowings() {
        List<BorrowingResponse> response = borrowingService.getMyBorrowings();
        return ResponseEntity.ok(
                ApiResponse.success("Daftar peminjaman berhasil diambil", response)
        );
    }

    @GetMapping
    @Operation(summary = "Lihat semua peminjaman", description = "Admin dan petugas dapat melihat semua peminjaman")
    public ResponseEntity<ApiResponse<List<BorrowingResponse>>> getAllBorrowings() {
        List<BorrowingResponse> response = borrowingService.getAllBorrowings();
        return ResponseEntity.ok(
                ApiResponse.success("Daftar peminjaman berhasil diambil", response)
        );
    }

    @GetMapping("/pending")
    @Operation(summary = "Lihat peminjaman pending", description = "Admin dan petugas melihat peminjaman yang perlu diproses")
    public ResponseEntity<ApiResponse<List<BorrowingResponse>>> getPendingBorrowings() {
        List<BorrowingResponse> response = borrowingService.getPendingBorrowings();
        return ResponseEntity.ok(
                ApiResponse.success("Daftar peminjaman pending berhasil diambil", response)
        );
    }

    @PutMapping("/{id}/process")
    @Operation(summary = "Proses peminjaman", description = "Setujui, tolak, atau selesaikan peminjaman")
    public ResponseEntity<ApiResponse<BorrowingResponse>> processBorrowing(
            @PathVariable Long id,
            @Valid @RequestBody BorrowingProcessRequest request,
            HttpServletRequest httpRequest) {
        BorrowingResponse response = borrowingService.processBorrowing(id, request, httpRequest);
        return ResponseEntity.ok(
                ApiResponse.success("Peminjaman berhasil diproses", response)
        );
    }
}
