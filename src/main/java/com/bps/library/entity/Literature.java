package com.bps.library.entity;

import com.bps.library.entity.enums.ConfidentialityLevel;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "literatures", indexes = {
        @Index(name = "idx_kategori", columnList = "kategori"),
        @Index(name = "idx_tahun", columnList = "tahun"),
        @Index(name = "idx_unit_penerbit", columnList = "unitPenerbit"),
        @Index(name = "idx_tingkat_kerahasiaan", columnList = "tingkatKerahasiaan")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Literature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Judul tidak boleh kosong")
    @Size(min = 5, max = 200, message = "Judul harus 5-200 karakter")
    @Column(nullable = false, length = 200)
    private String judul;

    @NotBlank(message = "Deskripsi tidak boleh kosong")
    @Size(min = 10, max = 1000, message = "Deskripsi harus 10-1000 karakter")
    @Column(nullable = false, length = 1000)
    private String deskripsi;

    @NotBlank(message = "Kategori tidak boleh kosong")
    @Column(nullable = false, length = 50)
    private String kategori;

    @NotNull(message = "Tahun tidak boleh kosong")
    @Min(value = 1945, message = "Tahun minimal 1945")
    @Max(value = 2100, message = "Tahun maksimal 2100")
    @Column(nullable = false)
    private Integer tahun;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ConfidentialityLevel tingkatKerahasiaan = ConfidentialityLevel.PUBLIK_INTERNAL;

    @NotBlank(message = "Unit penerbit tidak boleh kosong")
    @Column(nullable = false, length = 100)
    private String unitPenerbit;

    @Size(max = 500, message = "File URL maksimal 500 karakter")
    @Column(length = 500)
    private String fileUrl;

    @Column(length = 500)
    private String metadataKegiatan;

    @Column(nullable = false)
    private Integer downloadCount = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    // Relationships
    @OneToMany(mappedBy = "literature", cascade = CascadeType.ALL)
    private Set<Borrowing> borrowings = new HashSet<>();

    // Helper methods
    public boolean isAccessibleBy(User user) {
        if (user.isAdmin()) return true;

        switch (this.tingkatKerahasiaan) {
            case PUBLIK_INTERNAL:
                return true;
            case TERBATAS:
                return user.getUnitKerja().equals(this.unitPenerbit) || user.isPetugas();
            case RAHASIA:
                return (user.getUnitKerja().equals(this.unitPenerbit) && user.isPetugas())
                        || user.isAdmin();
            default:
                return false;
        }
    }

    public void incrementDownloadCount() {
        this.downloadCount++;
    }
}