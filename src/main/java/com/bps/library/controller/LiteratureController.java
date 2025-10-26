package com.bps.library.controller;

import com.bps.library.dto.request.LiteratureCreateRequest;
import com.bps.library.dto.request.LiteratureUpdateRequest;
import com.bps.library.dto.response.ApiResponse;
import com.bps.library.dto.response.LiteratureResponse;
import com.bps.library.service.LiteratureService;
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
@RequestMapping("/api/literatures")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Manajemen Literatur", description = "API untuk manajemen koleksi literatur")
public class LiteratureController {

    private final LiteratureService literatureService;

    @PostMapping
    @Operation(summary = "Buat literatur baru", description = "Admin dan petugas dapat membuat literatur")
    public ResponseEntity<ApiResponse<LiteratureResponse>> createLiterature(
            @Valid @RequestBody LiteratureCreateRequest request,
            HttpServletRequest httpRequest) {
        LiteratureResponse response = literatureService.createLiterature(request, httpRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success("Literatur berhasil dibuat", response)
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Lihat detail literatur", description = "Melihat detail literatur berdasarkan ID")
    public ResponseEntity<ApiResponse<LiteratureResponse>> getLiteratureById(@PathVariable Long id) {
        LiteratureResponse response = literatureService.getLiteratureById(id);
        return ResponseEntity.ok(
                ApiResponse.success("Literatur berhasil diambil", response)
        );
    }

    @GetMapping
    @Operation(summary = "Lihat semua literatur", description = "Mendapatkan daftar semua literatur yang dapat diakses")
    public ResponseEntity<ApiResponse<List<LiteratureResponse>>> getAllLiteratures() {
        List<LiteratureResponse> response = literatureService.getAllLiteratures();
        return ResponseEntity.ok(
                ApiResponse.success("Daftar literatur berhasil diambil", response)
        );
    }

    @GetMapping("/search")
    @Operation(summary = "Cari literatur", description = "Mencari literatur berdasarkan keyword")
    public ResponseEntity<ApiResponse<List<LiteratureResponse>>> searchLiteratures(
            @RequestParam String keyword) {
        List<LiteratureResponse> response = literatureService.searchLiteratures(keyword);
        return ResponseEntity.ok(
                ApiResponse.success("Hasil pencarian literatur", response)
        );
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "Lihat literatur by kategori", description = "Filter literatur berdasarkan kategori")
    public ResponseEntity<ApiResponse<List<LiteratureResponse>>> getLiteraturesByCategory(
            @PathVariable String category) {
        List<LiteratureResponse> response = literatureService.getLiteraturesByCategory(category);
        return ResponseEntity.ok(
                ApiResponse.success("Daftar literatur berhasil diambil", response)
        );
    }

    @GetMapping("/year/{year}")
    @Operation(summary = "Lihat literatur by tahun", description = "Filter literatur berdasarkan tahun")
    public ResponseEntity<ApiResponse<List<LiteratureResponse>>> getLiteraturesByYear(
            @PathVariable Integer year) {
        List<LiteratureResponse> response = literatureService.getLiteraturesByYear(year);
        return ResponseEntity.ok(
                ApiResponse.success("Daftar literatur berhasil diambil", response)
        );
    }

    @GetMapping("/top-downloaded")
    @Operation(summary = "Literatur paling banyak diunduh", description = "Top 10 literatur dengan download terbanyak")
    public ResponseEntity<ApiResponse<List<LiteratureResponse>>> getTopDownloadedLiteratures() {
        List<LiteratureResponse> response = literatureService.getTopDownloadedLiteratures();
        return ResponseEntity.ok(
                ApiResponse.success("Top literatur berhasil diambil", response)
        );
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update literatur", description = "Update informasi literatur")
    public ResponseEntity<ApiResponse<LiteratureResponse>> updateLiterature(
            @PathVariable Long id,
            @Valid @RequestBody LiteratureUpdateRequest request,
            HttpServletRequest httpRequest) {
        LiteratureResponse response = literatureService.updateLiterature(id, request, httpRequest);
        return ResponseEntity.ok(
                ApiResponse.success("Literatur berhasil diupdate", response)
        );
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Hapus literatur", description = "Hanya admin yang dapat menghapus literatur")
    public ResponseEntity<ApiResponse<Void>> deleteLiterature(
            @PathVariable Long id,
            HttpServletRequest httpRequest) {
        literatureService.deleteLiterature(id, httpRequest);
        return ResponseEntity.ok(
                ApiResponse.success("Literatur berhasil dihapus", null)
        );
    }

    @PostMapping("/{id}/download")
    @Operation(summary = "Download dokumen", description = "Increment download count dan log aktivitas")
    public ResponseEntity<ApiResponse<Void>> downloadDocument(
            @PathVariable Long id,
            HttpServletRequest httpRequest) {
        literatureService.incrementDownloadCount(id, httpRequest);
        return ResponseEntity.ok(
                ApiResponse.success("Download berhasil direkam", null)
        );
    }
}