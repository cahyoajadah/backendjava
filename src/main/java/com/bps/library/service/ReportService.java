package com.bps.library.service;

import com.bps.library.entity.User;
import com.bps.library.entity.enums.ActionType;
import com.bps.library.exception.UnauthorizedException;
import com.bps.library.repository.*;
import com.bps.library.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final UserRepository userRepository;
    private final LiteratureRepository literatureRepository;
    private final BorrowingRepository borrowingRepository;
    private final LiteratureRequestRepository requestRepository;
    private final AuditLogRepository auditLogRepository;
    private final SecurityUtils securityUtils;

    public Map<String, Object> getSystemStatistics() {
        User currentUser = securityUtils.getCurrentUser();

        if (!currentUser.isAdmin()) {
            throw new UnauthorizedException("Hanya admin yang dapat melihat statistik sistem");
        }

        Map<String, Object> stats = new HashMap<>();

        // User statistics
        stats.put("totalUsers", userRepository.count());
        stats.put("activeUsers", userRepository.findByActiveTrue().size());
        stats.put("totalAdmins", userRepository.findByRole(
                com.bps.library.entity.enums.Role.ADMIN_PERPUS).size());
        stats.put("totalPetugas", userRepository.findByRole(
                com.bps.library.entity.enums.Role.PETUGAS_UNIT).size());

        // Literature statistics
        stats.put("totalLiteratures", literatureRepository.count());

        // Borrowing statistics
        stats.put("totalBorrowings", borrowingRepository.count());
        stats.put("pendingBorrowings", borrowingRepository.findByStatus(
                com.bps.library.entity.enums.BorrowingStatus.DIAJUKAN).size());
        stats.put("approvedBorrowings", borrowingRepository.findByStatus(
                com.bps.library.entity.enums.BorrowingStatus.DISETUJUI).size());

        // Request statistics
        stats.put("totalRequests", requestRepository.count());
        stats.put("pendingRequests", requestRepository.countPendingRequests());

        return stats;
    }

    public Map<String, Object> getActivityReport(int days) {
        User currentUser = securityUtils.getCurrentUser();

        if (!currentUser.isAdmin()) {
            throw new UnauthorizedException("Hanya admin yang dapat melihat laporan aktivitas");
        }

        LocalDateTime since = LocalDateTime.now().minusDays(days);
        Map<String, Object> report = new HashMap<>();

        report.put("period", days + " hari terakhir");
        report.put("periodStart", since);
        report.put("periodEnd", LocalDateTime.now());

        // Login activity
        long loginCount = auditLogRepository.countActionSince(ActionType.LOGIN, since);
        report.put("totalLogins", loginCount);

        // Active users
        long activeUsers = userRepository.countActiveUsersSince(since);
        report.put("activeUsers", activeUsers);

        // Document downloads
        long downloadCount = auditLogRepository.countActionSince(ActionType.DOWNLOAD_DOCUMENT, since);
        report.put("totalDownloads", downloadCount);

        // Borrowing activity
        long approvedBorrowings = borrowingRepository.countApprovedSince(since);
        report.put("approvedBorrowings", approvedBorrowings);

        // Request activity
        long newRequests = requestRepository.countRequestsSince(since);
        report.put("newRequests", newRequests);

        return report;
    }

    public Map<String, Object> getUnitStatistics(String unitKerja) {
        User currentUser = securityUtils.getCurrentUser();

        // Admin can view all units, petugas only their own unit
        if (!currentUser.isAdmin() && !currentUser.getUnitKerja().equals(unitKerja)) {
            throw new UnauthorizedException("Anda tidak memiliki akses ke statistik unit ini");
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("unitKerja", unitKerja);

        // User count in unit
        long userCount = userRepository.countByUnitKerja(unitKerja);
        stats.put("totalUsers", userCount);

        // Literature count from unit
        long literatureCount = literatureRepository.countByUnitPenerbit(unitKerja);
        stats.put("totalLiteratures", literatureCount);

        // Borrowing count
        long borrowingCount = borrowingRepository.findByUnitKerja(unitKerja).size();
        stats.put("totalBorrowings", borrowingCount);

        return stats;
    }

    public Map<String, Object> getTopLiteratures(int limit) {
        User currentUser = securityUtils.getCurrentUser();

        Map<String, Object> report = new HashMap<>();
        report.put("topLiteratures", literatureRepository.findTopDownloaded().stream()
                .limit(limit)
                .map(lit -> Map.of(
                        "id", lit.getId(),
                        "judul", lit.getJudul(),
                        "downloadCount", lit.getDownloadCount(),
                        "unitPenerbit", lit.getUnitPenerbit()
                ))
                .toList());

        return report;
    }
}