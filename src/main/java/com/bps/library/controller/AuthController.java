package com.bps.library.controller;

import com.bps.library.dto.request.LoginRequest;
import com.bps.library.dto.request.RegisterRequest;
import com.bps.library.dto.response.ApiResponse;
import com.bps.library.dto.response.LoginResponse;
import com.bps.library.dto.response.UserResponse;
import com.bps.library.entity.User;
import com.bps.library.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autentikasi", description = "API untuk autentikasi pengguna")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Login pengguna", description = "Login dengan email dan password")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {
        LoginResponse response = authService.login(request, httpRequest);
        return ResponseEntity.ok(
                ApiResponse.success("Login berhasil", response)
        );
    }

    @PostMapping("/register")
    @Operation(summary = "Registrasi pengguna baru", description = "Mendaftarkan pegawai BPS baru")
    public ResponseEntity<ApiResponse<UserResponse>> register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletRequest httpRequest) {
        User user = authService.register(request, httpRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success("Registrasi berhasil", UserResponse.fromEntity(user))
        );
    }
}