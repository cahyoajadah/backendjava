package com.bps.library.dto.request;

import com.bps.library.entity.enums.ConfidentialityLevel;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LiteratureCreateRequest {

    @NotBlank(message = "Judul tidak boleh kosong")
    @Size(min = 5, max = 200, message = "Judul harus 5-200 karakter")
    private String judul;

    @NotBlank(message = "Deskripsi tidak boleh kosong")
    @Size(min = 10, max = 1000, message = "Deskripsi harus 10-1000 karakter")
    private String deskripsi;

    @NotBlank(message = "Kategori tidak boleh kosong")
    private String kategori;

    @NotNull(message = "Tahun tidak boleh kosong")
    @Min(value = 1945, message = "Tahun minimal 1945")
    @Max(value = 2100, message = "Tahun maksimal 2100")
    private Integer tahun;

    @NotNull(message = "Tingkat kerahasiaan tidak boleh kosong")
    private ConfidentialityLevel tingkatKerahasiaan;

    @NotBlank(message = "Unit penerbit tidak boleh kosong")
    private String unitPenerbit;

    private String fileUrl;

    private String metadataKegiatan;
}