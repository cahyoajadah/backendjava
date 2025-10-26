package com.bps.library.entity;

import com.bps.library.entity.enums.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_nip", columnList = "nip"),
        @Index(name = "idx_email", columnList = "email"),
        @Index(name = "idx_unit_kerja", columnList = "unitKerja")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "NIP tidak boleh kosong")
    @Size(min = 9, max = 18, message = "NIP harus 9-18 karakter")
    @Column(nullable = false, unique = true, length = 18)
    private String nip;

    @NotBlank(message = "Nama tidak boleh kosong")
    @Size(min = 3, max = 100, message = "Nama harus 3-100 karakter")
    @Column(nullable = false, length = 100)
    private String nama;

    @NotBlank(message = "Email tidak boleh kosong")
    @Email(message = "Format email tidak valid")
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @NotBlank(message = "Password tidak boleh kosong")
    @Size(min = 8, message = "Password minimal 8 karakter")
    @Column(nullable = false)
    private String password;

    @NotBlank(message = "Unit kerja tidak boleh kosong")
    @Column(nullable = false, length = 100)
    private String unitKerja;

    @Size(max = 50, message = "Jabatan maksimal 50 karakter")
    @Column(length = 50)
    private String jabatan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role = Role.PEGAWAI;

    @Column(nullable = false)
    private Boolean active = true;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column
    private LocalDateTime lastLoginAt;

    // Relationships
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Borrowing> borrowings = new HashSet<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<LiteratureRequest> literatureRequests = new HashSet<>();

    @OneToMany(mappedBy = "creator", cascade = CascadeType.ALL)
    private Set<Literature> createdLiteratures = new HashSet<>();

    // Helper methods
    public boolean isAdmin() {
        return this.role == Role.ADMIN_PERPUS;
    }

    public boolean isPetugas() {
        return this.role == Role.PETUGAS_UNIT;
    }

    public boolean isPegawai() {
        return this.role == Role.PEGAWAI;
    }
}