package com.bps.library.service;

import com.bps.library.dto.request.ChangePasswordRequest;
import com.bps.library.dto.request.UpdateProfileRequest;
import com.bps.library.dto.response.UserResponse;
import com.bps.library.entity.User;
import com.bps.library.entity.enums.ActionType;
import com.bps.library.exception.BadRequestException;
import com.bps.library.exception.ResourceNotFoundException;
import com.bps.library.exception.UnauthorizedException;
import com.bps.library.repository.UserRepository;
import com.bps.library.util.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecurityUtils securityUtils;
    private final AuditLogService auditLogService;

    public UserResponse getProfile() {
        User user = securityUtils.getCurrentUser();
        if (user == null) {
            throw new UnauthorizedException("User tidak terautentikasi");
        }
        return UserResponse.fromEntity(user);
    }

    public UserResponse getUserById(Long id) {
        User currentUser = securityUtils.getCurrentUser();
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User tidak ditemukan"));

        // Only admin or the user themselves can view profile
        if (!currentUser.isAdmin() && !currentUser.getId().equals(id)) {
            throw new UnauthorizedException("Anda tidak memiliki akses ke profil ini");
        }

        return UserResponse.fromEntity(user);
    }

    public List<UserResponse> getAllUsers() {
        User currentUser = securityUtils.getCurrentUser();

        // Only admin can view all users
        if (!currentUser.isAdmin()) {
            throw new UnauthorizedException("Hanya admin yang dapat melihat semua user");
        }

        return userRepository.findAll().stream()
                .map(UserResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public List<UserResponse> getUsersByUnitKerja(String unitKerja) {
        User currentUser = securityUtils.getCurrentUser();

        // Admin can view all, others can only view their unit
        if (!currentUser.isAdmin() && !currentUser.getUnitKerja().equals(unitKerja)) {
            throw new UnauthorizedException("Anda hanya dapat melihat user dari unit kerja Anda");
        }

        return userRepository.findByUnitKerja(unitKerja).stream()
                .map(UserResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public UserResponse updateProfile(UpdateProfileRequest request, HttpServletRequest httpRequest) {
        User user = securityUtils.getCurrentUser();

        // Check email uniqueness if changed
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new BadRequestException("Email sudah digunakan");
            }
            user.setEmail(request.getEmail());
        }

        if (request.getNama() != null) {
            user.setNama(request.getNama());
        }

        if (request.getUnitKerja() != null) {
            user.setUnitKerja(request.getUnitKerja());
        }

        if (request.getJabatan() != null) {
            user.setJabatan(request.getJabatan());
        }

        user = userRepository.save(user);

        // Log activity
        auditLogService.logAction(
                user.getId(),
                ActionType.UPDATE_PROFILE,
                "User",
                user.getId(),
                "Update profil user",
                httpRequest
        );

        return UserResponse.fromEntity(user);
    }

    @Transactional
    public void changePassword(ChangePasswordRequest request, HttpServletRequest httpRequest) {
        User user = securityUtils.getCurrentUser();

        // Verify old password
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BadRequestException("Password lama tidak sesuai");
        }

        // Verify new password confirmation
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("Konfirmasi password tidak sesuai");
        }

        // Update password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Log activity
        auditLogService.logAction(
                user.getId(),
                ActionType.CHANGE_PASSWORD,
                "User",
                user.getId(),
                "Ganti password",
                httpRequest
        );
    }

    @Transactional
    public void deleteAccount(HttpServletRequest httpRequest) {
        User user = securityUtils.getCurrentUser();

        // Soft delete - just deactivate
        user.setActive(false);
        userRepository.save(user);

        // Log activity
        auditLogService.logAction(
                user.getId(),
                ActionType.LOGOUT,
                "User",
                user.getId(),
                "Hapus akun (deaktivasi)",
                httpRequest
        );
    }
}