package com.bps.library.dto.response;

import com.bps.library.entity.Literature;
import com.bps.library.entity.enums.ConfidentialityLevel;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LiteratureResponse {
    private Long id;
    private String judul;
    private String deskripsi;
    private String kategori;
    private Integer tahun;
    private ConfidentialityLevel tingkatKerahasiaan;
    private String unitPenerbit;
    private String fileUrl;
    private String metadataKegiatan;
    private Integer downloadCount;
    private String creatorName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static LiteratureResponse fromEntity(Literature literature) {
        return LiteratureResponse.builder()
                .id(literature.getId())
                .judul(literature.getJudul())
                .deskripsi(literature.getDeskripsi())
                .kategori(literature.getKategori())
                .tahun(literature.getTahun())
                .tingkatKerahasiaan(literature.getTingkatKerahasiaan())
                .unitPenerbit(literature.getUnitPenerbit())
                .fileUrl(literature.getFileUrl())
                .metadataKegiatan(literature.getMetadataKegiatan())
                .downloadCount(literature.getDownloadCount())
                .creatorName(literature.getCreator().getNama())
                .createdAt(literature.getCreatedAt())
                .updatedAt(literature.getUpdatedAt())
                .build();
    }
}