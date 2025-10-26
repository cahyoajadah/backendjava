package com.bps.library.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NewLiteratureRequest {

    @NotBlank(message = "Judul literatur tidak boleh kosong")
    @Size(min = 5, max = 200, message = "Judul harus 5-200 karakter")
    private String judulLiteratur;

    @NotBlank(message = "Deskripsi tidak boleh kosong")
    @Size(min = 10, max = 1000, message = "Deskripsi harus 10-1000 karakter")
    private String deskripsi;

    private String kategoriDiinginkan;

    private Integer tahunDiinginkan;

    @NotBlank(message = "Alasan permintaan tidak boleh kosong")
    @Size(max = 500, message = "Alasan maksimal 500 karakter")
    private String alasanPermintaan;
}