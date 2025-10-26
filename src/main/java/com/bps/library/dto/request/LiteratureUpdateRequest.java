package com.bps.library.dto.request;

import com.bps.library.entity.enums.ConfidentialityLevel;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LiteratureUpdateRequest {

    @Size(min = 5, max = 200, message = "Judul harus 5-200 karakter")
    private String judul;

    @Size(min = 10, max = 1000, message = "Deskripsi harus 10-1000 karakter")
    private String deskripsi;

    private String kategori;

    @Min(value = 1945, message = "Tahun minimal 1945")
    @Max(value = 2100, message = "Tahun maksimal 2100")
    private Integer tahun;

    private ConfidentialityLevel tingkatKerahasiaan;

    private String unitPenerbit;

    private String fileUrl;

    private String metadataKegiatan;
}