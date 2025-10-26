package com.bps.library.dto.response;

import com.bps.library.entity.User;
import com.bps.library.entity.enums.Role;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {
    private Long id;
    private String nip;
    private String nama;
    private String email;
    private String unitKerja;
    private String jabatan;
    private Role role;
    private Boolean active;
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;

    public static UserResponse fromEntity(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .nip(user.getNip())
                .nama(user.getNama())
                .email(user.getEmail())
                .unitKerja(user.getUnitKerja())
                .jabatan(user.getJabatan())
                .role(user.getRole())
                .active(user.getActive())
                .lastLoginAt(user.getLastLoginAt())
                .createdAt(user.getCreatedAt())
                .build();
    }
}