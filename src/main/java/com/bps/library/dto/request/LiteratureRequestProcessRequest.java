package com.bps.library.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LiteratureRequestProcessRequest {

    @NotBlank(message = "Aksi tidak boleh kosong")
    @Pattern(regexp = "SETUJUI|TOLAK", message = "Aksi harus SETUJUI atau TOLAK")
    private String action;

    @Size(max = 500, message = "Catatan maksimal 500 karakter")
    private String catatanAdmin;
}