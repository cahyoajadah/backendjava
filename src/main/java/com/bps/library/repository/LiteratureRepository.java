package com.bps.library.repository;

import com.bps.library.entity.Literature;
import com.bps.library.entity.enums.ConfidentialityLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LiteratureRepository extends JpaRepository<Literature, Long> {
    List<Literature> findByKategori(String kategori);
    List<Literature> findByTahun(Integer tahun);
    List<Literature> findByUnitPenerbit(String unitPenerbit);
    List<Literature> findByTingkatKerahasiaan(ConfidentialityLevel level);

    @Query("SELECT l FROM Literature l WHERE " +
            "LOWER(l.judul) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(l.deskripsi) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(l.kategori) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Literature> searchByKeyword(@Param("keyword") String keyword);

    @Query("SELECT l FROM Literature l WHERE l.kategori = :kategori AND l.tahun = :tahun")
    List<Literature> findByKategoriAndTahun(String kategori, Integer tahun);

    @Query("SELECT l FROM Literature l ORDER BY l.downloadCount DESC")
    List<Literature> findTopDownloaded();

    @Query("SELECT COUNT(l) FROM Literature l WHERE l.unitPenerbit = :unitPenerbit")
    long countByUnitPenerbit(String unitPenerbit);
}