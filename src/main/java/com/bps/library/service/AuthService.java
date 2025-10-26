package com.bps.library.service;

import com.bps.library.dto.request.LoginRequest;
import com.bps.library.dto.request.RegisterRequest;
import com.bps.library.dto.response.LoginResponse;
import com.bps.library.entity.User;
import com.bps.library.entity.enums.ActionType;
import com.bps.library.exception.BadRequestException;
import com.bps.library.repository.UserRepository;
import com.bps.library.security.JwtTokenProvider;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final AuditLogService auditLogService;

    @Transactional
    public LoginResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        // Authenticate
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // Load user
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("User tidak ditemukan"));

        if (!user.getActive()) {
            throw new BadRequestException("Akun tidak aktif");
        }

        // Update last login
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        // Generate token
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
        String token = jwtTokenProvider.generateToken(userDetails);

        // Log activity
        auditLogService.logAction(
                user.getId(),
                ActionType.LOGIN,
                null,
                null,
                "User login berhasil",
                httpRequest
        );

        return LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .nama(user.getNama())
                .email(user.getEmail())
                .role(user.getRole())
                .unitKerja(user.getUnitKerja())
                .build();
    }

    @Transactional
    public User register(RegisterRequest request, HttpServletRequest httpRequest) {
        // Validate unique fields
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email sudah terdaftar");
        }

        if (userRepository.existsByNip(request.getNip())) {
            throw new BadRequestException("NIP sudah terdaftar");
        }

        // Create user
        User user = User.builder()
                .nip(request.getNip())
                .nama(request.getNama())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .unitKerja(request.getUnitKerja())
                .jabatan(request.getJabatan())
                .role(request.getRole() != null ? request.getRole() :
                        com.bps.library.entity.enums.Role.PEGAWAI)
                .active(true)
                .build();

        user = userRepository.save(user);

        // Log activity
        auditLogService.logAction(
                user.getId(),
                ActionType.REGISTER,
                "User",
                user.getId(),
                "Registrasi user baru: " + user.getNama(),
                httpRequest
        );

        return user;
    }
}