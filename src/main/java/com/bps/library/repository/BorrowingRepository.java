package com.bps.library.repository;

import com.bps.library.entity.Borrowing;
import com.bps.library.entity.User;
import com.bps.library.entity.enums.BorrowingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BorrowingRepository extends JpaRepository<Borrowing, Long> {
    List<Borrowing> findByUser(User user);
    List<Borrowing> findByStatus(BorrowingStatus status);
    List<Borrowing> findByUserAndStatus(User user, BorrowingStatus status);

    @Query("SELECT b FROM Borrowing b WHERE b.user.unitKerja = :unitKerja")
    List<Borrowing> findByUnitKerja(String unitKerja);

    @Query("SELECT b FROM Borrowing b WHERE b.status = :status AND b.user.unitKerja = :unitKerja")
    List<Borrowing> findByStatusAndUnitKerja(BorrowingStatus status, String unitKerja);

    @Query("SELECT COUNT(b) FROM Borrowing b WHERE b.status = 'DISETUJUI' AND b.tanggalPersetujuan >= :since")
    long countApprovedSince(LocalDateTime since);

    @Query("SELECT b FROM Borrowing b WHERE b.literature.id = :literatureId")
    List<Borrowing> findByLiteratureId(Long literatureId);
}
