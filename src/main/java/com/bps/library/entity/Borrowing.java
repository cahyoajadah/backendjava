package com.bps.library.entity;

import com.bps.library.entity.enums.BorrowingStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "borrowings", indexes = {
        @Index(name = "idx_user", columnList = "user_id"),
        @Index(name = "idx_literature", columnList = "literature_id"),
        @Index(name = "idx_status", columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Borrowing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "literature_id", nullable = false)
    private Literature literature;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BorrowingStatus status = BorrowingStatus.DIAJUKAN;

    @Column(length = 500)
    private String keterangan;

    @Column(length = 500)
    private String alasanPenolakan;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime tanggalPengajuan;

    @Column
    private LocalDateTime tanggalPersetujuan;

    @Column
    private LocalDateTime tanggalSelesai;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    // Helper methods
    public boolean canBeDownloaded() {
        return this.status == BorrowingStatus.DISETUJUI;
    }

    public boolean canBeProcessed() {
        return this.status == BorrowingStatus.DIAJUKAN;
    }
}
