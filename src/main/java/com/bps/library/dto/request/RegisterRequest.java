package com.bps.library.dto.request;

import com.bps.library.entity.enums.Role;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "NIP tidak boleh kosong")
    @Size(min = 9, max = 18, message = "NIP harus 9-18 karakter")
    private String nip;

    @NotBlank(message = "Nama tidak boleh kosong")
    @Size(min = 3, max = 100, message = "Nama harus 3-100 karakter")
    private String nama;

    @NotBlank(message = "Email tidak boleh kosong")
    @Email(message = "Format email tidak valid")
    @Pattern(regexp = ".*@bps\\.go\\.id$", message = "Email harus menggunakan domain @bps.go.id")
    private String email;

    @NotBlank(message = "Password tidak boleh kosong")
    @Size(min = 8, message = "Password minimal 8 karakter")
    private String password;

    @NotBlank(message = "Unit kerja tidak boleh kosong")
    private String unitKerja;

    private String jabatan;

    private Role role = Role.PEGAWAI;
}