package com.bps.library.repository;

import com.bps.library.entity.LiteratureRequest;
import com.bps.library.entity.User;
import com.bps.library.entity.enums.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LiteratureRequestRepository extends JpaRepository<LiteratureRequest, Long> {
    List<LiteratureRequest> findByUser(User user);
    List<LiteratureRequest> findByStatus(RequestStatus status);
    List<LiteratureRequest> findByUserAndStatus(User user, RequestStatus status);

    @Query("SELECT lr FROM LiteratureRequest lr WHERE lr.user.unitKerja = :unitKerja")
    List<LiteratureRequest> findByUnitKerja(String unitKerja);

    @Query("SELECT COUNT(lr) FROM LiteratureRequest lr WHERE lr.status = 'DIAJUKAN'")
    long countPendingRequests();

    @Query("SELECT COUNT(lr) FROM LiteratureRequest lr WHERE lr.tanggalPengajuan >= :since")
    long countRequestsSince(LocalDateTime since);
}