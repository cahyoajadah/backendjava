// UserController.java
package com.bps.library.controller;

import com.bps.library.dto.request.ChangePasswordRequest;
import com.bps.library.dto.request.UpdateProfileRequest;
import com.bps.library.dto.response.ApiResponse;
import com.bps.library.dto.response.UserResponse;
import com.bps.library.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Manajemen Pengguna", description = "API untuk manajemen pengguna")
public class UserController {

    private final UserService userService;

    @GetMapping("/profile")
    @Operation(summary = "Lihat profil sendiri", description = "Mendapatkan informasi profil user yang sedang login")
    public ResponseEntity<ApiResponse<UserResponse>> getProfile() {
        UserResponse response = userService.getProfile();
        return ResponseEntity.ok(
                ApiResponse.success("Profil berhasil diambil", response)
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Lihat profil user by ID", description = "Admin atau user sendiri dapat melihat profil")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        UserResponse response = userService.getUserById(id);
        return ResponseEntity.ok(
                ApiResponse.success("User berhasil diambil", response)
        );
    }

    @GetMapping
    @Operation(summary = "Lihat semua user", description = "Hanya admin yang dapat melihat semua user")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        List<UserResponse> response = userService.getAllUsers();
        return ResponseEntity.ok(
                ApiResponse.success("Daftar user berhasil diambil", response)
        );
    }

    @GetMapping("/unit/{unitKerja}")
    @Operation(summary = "Lihat user by unit kerja", description = "Admin dapat melihat semua, petugas hanya unit sendiri")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getUsersByUnit(
            @PathVariable String unitKerja) {
        List<UserResponse> response = userService.getUsersByUnitKerja(unitKerja);
        return ResponseEntity.ok(
                ApiResponse.success("Daftar user berhasil diambil", response)
        );
    }

    @PutMapping("/profile")
    @Operation(summary = "Update profil", description = "Update informasi profil user")
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            HttpServletRequest httpRequest) {
        UserResponse response = userService.updateProfile(request, httpRequest);
        return ResponseEntity.ok(
                ApiResponse.success("Profil berhasil diupdate", response)
        );
    }

    @PutMapping("/change-password")
    @Operation(summary = "Ganti password", description = "Mengganti password user")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            HttpServletRequest httpRequest) {
        userService.changePassword(request, httpRequest);
        return ResponseEntity.ok(
                ApiResponse.success("Password berhasil diubah", null)
        );
    }

    @DeleteMapping("/account")
    @Operation(summary = "Hapus akun", description = "Soft delete akun (deaktivasi)")
    public ResponseEntity<ApiResponse<Void>> deleteAccount(HttpServletRequest httpRequest) {
        userService.deleteAccount(httpRequest);
        return ResponseEntity.ok(
                ApiResponse.success("Akun berhasil dihapus", null)
        );
    }
}