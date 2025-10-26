package com.bps.library.dto.response;

import com.bps.library.entity.LiteratureRequest;
import com.bps.library.entity.enums.RequestStatus;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LiteratureRequestResponse {
    private Long id;
    private Long userId;
    private String userName;
    private String judulLiteratur;
    private String deskripsi;
    private String kategoriDiinginkan;
    private Integer tahunDiinginkan;
    private String alasanPermintaan;
    private RequestStatus status;
    private String catatanAdmin;
    private LocalDateTime tanggalPengajuan;
    private LocalDateTime tanggalProses;
    private String processedByName;

    public static LiteratureRequestResponse fromEntity(LiteratureRequest request) {
        return LiteratureRequestResponse.builder()
                .id(request.getId())
                .userId(request.getUser().getId())
                .userName(request.getUser().getNama())
                .judulLiteratur(request.getJudulLiteratur())
                .deskripsi(request.getDeskripsi())
                .kategoriDiinginkan(request.getKategoriDiinginkan())
                .tahunDiinginkan(request.getTahunDiinginkan())
                .alasanPermintaan(request.getAlasanPermintaan())
                .status(request.getStatus())
                .catatanAdmin(request.getCatatanAdmin())
                .tanggalPengajuan(request.getTanggalPengajuan())
                .tanggalProses(request.getTanggalProses())
                .processedByName(request.getProcessedBy() != null ?
                        request.getProcessedBy().getNama() : null)
                .build();
    }
}