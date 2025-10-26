package com.bps.library.entity;

import com.bps.library.entity.enums.RequestStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "literature_requests", indexes = {
        @Index(name = "idx_user", columnList = "user_id"),
        @Index(name = "idx_status", columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LiteratureRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotBlank(message = "Judul literatur tidak boleh kosong")
    @Size(min = 5, max = 200, message = "Judul harus 5-200 karakter")
    @Column(nullable = false, length = 200)
    private String judulLiteratur;

    @NotBlank(message = "Deskripsi tidak boleh kosong")
    @Size(min = 10, max = 1000, message = "Deskripsi harus 10-1000 karakter")
    @Column(nullable = false, length = 1000)
    private String deskripsi;

    @Column(length = 100)
    private String kategoriDiinginkan;

    @Column
    private Integer tahunDiinginkan;

    @NotBlank(message = "Alasan permintaan tidak boleh kosong")
    @Column(nullable = false, length = 500)
    private String alasanPermintaan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RequestStatus status = RequestStatus.DIAJUKAN;

    @Column(length = 500)
    private String catatanAdmin;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime tanggalPengajuan;

    @Column
    private LocalDateTime tanggalProses;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "processed_by")
    private User processedBy;
}