package com.bps.library.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProfileRequest {

    @Size(min = 3, max = 100, message = "Nama harus 3-100 karakter")
    private String nama;

    @Email(message = "Format email tidak valid")
    @Pattern(regexp = ".*@bps\\.go\\.id$", message = "Email harus menggunakan domain @bps.go.id")
    private String email;

    private String unitKerja;

    private String jabatan;
}
