package com.bps.library.dto.response;

import com.bps.library.entity.enums.Role;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponse {
    private String token;
    private String type = "Bearer";
    private Long userId;
    private String nama;
    private String email;
    private Role role;
    private String unitKerja;
}