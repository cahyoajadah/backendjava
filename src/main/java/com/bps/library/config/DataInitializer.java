package com.bps.library.config;

import com.bps.library.entity.Literature;
import com.bps.library.entity.User;
import com.bps.library.entity.enums.ConfidentialityLevel;
import com.bps.library.entity.enums.Role;
import com.bps.library.repository.LiteratureRepository;
import com.bps.library.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepository;
    private final LiteratureRepository literatureRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            // Check if data already exists
            if (userRepository.count() > 0) {
                System.out.println("Data sudah ada, skip inisialisasi");
                return;
            }

            System.out.println("Menginisialisasi dummy data...");

            // Create Admin
            User admin = User.builder()
                    .nip("199001012015011001")
                    .nama("Admin Perpustakaan")
                    .email("admin@bps.go.id")
                    .password(passwordEncoder.encode("admin123"))
                    .unitKerja("Pusat")
                    .jabatan("Administrator")
                    .role(Role.ADMIN_PERPUS)
                    .active(true)
                    .build();
            userRepository.save(admin);

            // Create Petugas
            User petugas1 = User.builder()
                    .nip("199002022015012001")
                    .nama("Petugas Statistik Sosial")
                    .email("petugas.sosial@bps.go.id")
                    .password(passwordEncoder.encode("petugas123"))
                    .unitKerja("Direktorat Statistik Sosial")
                    .jabatan("Kepala Seksi")
                    .role(Role.PETUGAS_UNIT)
                    .active(true)
                    .build();
            userRepository.save(petugas1);

            User petugas2 = User.builder()
                    .nip("199003032015013001")
                    .nama("Petugas Statistik Produksi")
                    .email("petugas.produksi@bps.go.id")
                    .password(passwordEncoder.encode("petugas123"))
                    .unitKerja("Direktorat Statistik Produksi")
                    .jabatan("Kepala Seksi")
                    .role(Role.PETUGAS_UNIT)
                    .active(true)
                    .build();
            userRepository.save(petugas2);

            // Create Pegawai
            User pegawai1 = User.builder()
                    .nip("199504042018011001")
                    .nama("Imanuddin")
                    .email("imanuddin@bps.go.id")
                    .password(passwordEncoder.encode("pegawai123"))
                    .unitKerja("Direktorat Statistik Sosial")
                    .jabatan("Statistisi Ahli Pertama")
                    .role(Role.PEGAWAI)
                    .active(true)
                    .build();
            userRepository.save(pegawai1);

            User pegawai2 = User.builder()
                    .nip("199605052019012001")
                    .nama("Ronaldo Wati")
                    .email("ronaldowati@bps.go.id")
                    .password(passwordEncoder.encode("pegawai123"))
                    .unitKerja("Direktorat Statistik Produksi")
                    .jabatan("Statistisi Ahli Muda")
                    .role(Role.PEGAWAI)
                    .active(true)
                    .build();
            userRepository.save(pegawai2);

            User pegawai3 = User.builder()
                    .nip("199706062020011001")
                    .nama("Ahmad Abe")
                    .email("ahmadabe@bps.go.id")
                    .password(passwordEncoder.encode("pegawai123"))
                    .unitKerja("Direktorat Statistik Distribusi")
                    .jabatan("Statistisi Penyelia")
                    .role(Role.PEGAWAI)
                    .active(true)
                    .build();
            userRepository.save(pegawai3);

            // Create Literatures
            Literature lit1 = Literature.builder()
                    .judul("Pedoman Survei Sosial Ekonomi Nasional (SUSENAS) 2024")
                    .deskripsi("Pedoman teknis pelaksanaan Survei Sosial Ekonomi Nasional tahun 2024 yang mencakup metodologi, instrumen, dan prosedur pengumpulan data")
                    .kategori("Pedoman Teknis")
                    .tahun(2024)
                    .tingkatKerahasiaan(ConfidentialityLevel.PUBLIK_INTERNAL)
                    .unitPenerbit("Direktorat Statistik Sosial")
                    .fileUrl("https://storage.bps.go.id/pedoman/susenas-2024.pdf")
                    .metadataKegiatan("SUSENAS;Survei;Sosial Ekonomi;Rumah Tangga")
                    .creator(petugas1)
                    .downloadCount(45)
                    .build();
            literatureRepository.save(lit1);

            Literature lit2 = Literature.builder()
                    .judul("Laporan Hasil Sensus Ekonomi 2023")
                    .deskripsi("Laporan komprehensif hasil Sensus Ekonomi 2023 yang memuat data usaha/perusahaan di seluruh Indonesia")
                    .kategori("Laporan Survei")
                    .tahun(2023)
                    .tingkatKerahasiaan(ConfidentialityLevel.TERBATAS)
                    .unitPenerbit("Direktorat Statistik Produksi")
                    .fileUrl("https://storage.bps.go.id/laporan/se2023.pdf")
                    .metadataKegiatan("Sensus Ekonomi;SE;Usaha;Perusahaan")
                    .creator(petugas2)
                    .downloadCount(32)
                    .build();
            literatureRepository.save(lit2);

            Literature lit3 = Literature.builder()
                    .judul("Metodologi Penghitungan Indeks Harga Konsumen")
                    .deskripsi("Dokumen yang menjelaskan metodologi lengkap dalam penghitungan Indeks Harga Konsumen (IHK) termasuk pemilihan komoditas dan penimbang")
                    .kategori("Dokumen Metodologi")
                    .tahun(2024)
                    .tingkatKerahasiaan(ConfidentialityLevel.PUBLIK_INTERNAL)
                    .unitPenerbit("Direktorat Statistik Distribusi")
                    .fileUrl("https://storage.bps.go.id/metodologi/ihk-2024.pdf")
                    .metadataKegiatan("IHK;Inflasi;Harga Konsumen;Metodologi")
                    .creator(admin)
                    .downloadCount(78)
                    .build();
            literatureRepository.save(lit3);

            Literature lit4 = Literature.builder()
                    .judul("Klasifikasi Baku Lapangan Usaha Indonesia (KBLI) 2020")
                    .deskripsi("Klasifikasi standar yang digunakan untuk mengkategorikan kegiatan ekonomi/lapangan usaha di Indonesia sesuai standar internasional")
                    .kategori("Standar dan Klasifikasi")
                    .tahun(2020)
                    .tingkatKerahasiaan(ConfidentialityLevel.PUBLIK_INTERNAL)
                    .unitPenerbit("Pusat")
                    .fileUrl("https://storage.bps.go.id/klasifikasi/kbli-2020.pdf")
                    .metadataKegiatan("KBLI;Klasifikasi;Lapangan Usaha;Standar")
                    .creator(admin)
                    .downloadCount(125)
                    .build();
            literatureRepository.save(lit4);

            Literature lit5 = Literature.builder()
                    .judul("Prosedur Keamanan Data Mikro Survei BPS")
                    .deskripsi("Dokumen rahasia yang memuat prosedur lengkap penanganan dan keamanan data mikro hasil survei BPS sesuai UU Statistik")
                    .kategori("Dokumen Keamanan")
                    .tahun(2024)
                    .tingkatKerahasiaan(ConfidentialityLevel.RAHASIA)
                    .unitPenerbit("Pusat")
                    .fileUrl("https://storage.bps.go.id/internal/keamanan-data-mikro.pdf")
                    .metadataKegiatan("Keamanan;Data Mikro;Rahasia;Prosedur")
                    .creator(admin)
                    .downloadCount(8)
                    .build();
            literatureRepository.save(lit5);

            Literature lit6 = Literature.builder()
                    .judul("Analisis Kemiskinan dan Ketimpangan 2023")
                    .deskripsi("Laporan analisis mendalam tentang kondisi kemiskinan dan ketimpangan pendapatan di Indonesia tahun 2023")
                    .kategori("Publikasi Analisis")
                    .tahun(2023)
                    .tingkatKerahasiaan(ConfidentialityLevel.PUBLIK_INTERNAL)
                    .unitPenerbit("Direktorat Statistik Sosial")
                    .fileUrl("https://storage.bps.go.id/publikasi/kemiskinan-2023.pdf")
                    .metadataKegiatan("Kemiskinan;Ketimpangan;Gini Ratio;Analisis")
                    .creator(petugas1)
                    .downloadCount(56)
                    .build();
            literatureRepository.save(lit6);

            Literature lit7 = Literature.builder()
                    .judul("Pedoman Wawancara Survei Angkatan Kerja Nasional (SAKERNAS)")
                    .deskripsi("Panduan teknis untuk petugas lapangan dalam melakukan wawancara SAKERNAS termasuk konsep dan definisi ketenagakerjaan")
                    .kategori("Pedoman Teknis")
                    .tahun(2024)
                    .tingkatKerahasiaan(ConfidentialityLevel.TERBATAS)
                    .unitPenerbit("Direktorat Statistik Sosial")
                    .fileUrl("https://storage.bps.go.id/pedoman/sakernas-2024.pdf")
                    .metadataKegiatan("SAKERNAS;Ketenagakerjaan;Angkatan Kerja;Wawancara")
                    .creator(petugas1)
                    .downloadCount(23)
                    .build();
            literatureRepository.save(lit7);

            Literature lit8 = Literature.builder()
                    .judul("Statistik Perdagangan Luar Negeri 2023")
                    .deskripsi("Publikasi resmi yang memuat data ekspor dan impor Indonesia tahun 2023 berdasarkan komoditas dan negara mitra")
                    .kategori("Publikasi Resmi")
                    .tahun(2023)
                    .tingkatKerahasiaan(ConfidentialityLevel.PUBLIK_INTERNAL)
                    .unitPenerbit("Direktorat Statistik Distribusi")
                    .fileUrl("https://storage.bps.go.id/publikasi/perdagangan-ln-2023.pdf")
                    .metadataKegiatan("Ekspor;Impor;Perdagangan;Luar Negeri")
                    .creator(admin)
                    .downloadCount(67)
                    .build();
            literatureRepository.save(lit8);

            System.out.println("\n==============================================");
            System.out.println("Dummy data berhasil diinisialisasi!");
            System.out.println("==============================================");
            System.out.println("\nData yang dibuat:");
            System.out.println("- " + userRepository.count() + " Users");
            System.out.println("- " + literatureRepository.count() + " Literatures");

            System.out.println("\nAkun Login untuk Testing:");
            System.out.println("==============================================");
            System.out.println("1. ADMIN");
            System.out.println("   Email    : admin@bps.go.id");
            System.out.println("   Password : admin123");
            System.out.println("   Role     : ADMIN_PERPUS");
            System.out.println("   Unit     : Pusat");
            System.out.println();
            System.out.println("2. PETUGAS (Statistik Sosial)");
            System.out.println("   Email    : petugas.sosial@bps.go.id");
            System.out.println("   Password : petugas123");
            System.out.println("   Role     : PETUGAS_UNIT");
            System.out.println("   Unit     : Direktorat Statistik Sosial");
            System.out.println();
            System.out.println("3. PETUGAS (Statistik Produksi)");
            System.out.println("   Email    : petugas.produksi@bps.go.id");
            System.out.println("   Password : petugas123");
            System.out.println("   Role     : PETUGAS_UNIT");
            System.out.println("   Unit     : Direktorat Statistik Produksi");
            System.out.println();
            System.out.println("4. PEGAWAI (Imanuddin)");
            System.out.println("   Email    : imanuddin@bps.go.id");
            System.out.println("   Password : pegawai123");
            System.out.println("   Role     : PEGAWAI");
            System.out.println("   Unit     : Direktorat Statistik Sosial");
            System.out.println();
            System.out.println("5. PEGAWAI (Ronaldo Wati)");
            System.out.println("   Email    : ronaldowati@bps.go.id");
            System.out.println("   Password : pegawai123");
            System.out.println("   Role     : PEGAWAI");
            System.out.println("   Unit     : Direktorat Statistik Produksi");
            System.out.println();
            System.out.println("6. PEGAWAI (Ahmad Abe)");
            System.out.println("   Email    : ahmadabe@bps.go.id");
            System.out.println("   Password : pegawai123");
            System.out.println("   Role     : PEGAWAI");
            System.out.println("   Unit     : Direktorat Statistik Distribusi");
            System.out.println("==============================================");
            System.out.println("\n🚀 Sistem siap digunakan!");
            System.out.println("📖 Swagger UI: http://localhost:8080/swagger-ui.html");
            System.out.println("==============================================\n");
        };
    }
}