package com.bps.library.dto.response;

import com.bps.library.entity.Borrowing;
import com.bps.library.entity.enums.BorrowingStatus;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BorrowingResponse {
    private Long id;
    private Long userId;
    private String userName;
    private Long literatureId;
    private String literatureTitle;
    private BorrowingStatus status;
    private String keterangan;
    private String alasanPenolakan;
    private LocalDateTime tanggalPengajuan;
    private LocalDateTime tanggalPersetujuan;
    private LocalDateTime tanggalSelesai;
    private String approvedByName;

    public static BorrowingResponse fromEntity(Borrowing borrowing) {
        return BorrowingResponse.builder()
                .id(borrowing.getId())
                .userId(borrowing.getUser().getId())
                .userName(borrowing.getUser().getNama())
                .literatureId(borrowing.getLiterature().getId())
                .literatureTitle(borrowing.getLiterature().getJudul())
                .status(borrowing.getStatus())
                .keterangan(borrowing.getKeterangan())
                .alasanPenolakan(borrowing.getAlasanPenolakan())
                .tanggalPengajuan(borrowing.getTanggalPengajuan())
                .tanggalPersetujuan(borrowing.getTanggalPersetujuan())
                .tanggalSelesai(borrowing.getTanggalSelesai())
                .approvedByName(borrowing.getApprovedBy() != null ?
                        borrowing.getApprovedBy().getNama() : null)
                .build();
    }
}