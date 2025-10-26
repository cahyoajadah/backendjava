package com.bps.library.service;

import com.bps.library.dto.request.BorrowingCreateRequest;
import com.bps.library.dto.request.BorrowingProcessRequest;
import com.bps.library.dto.response.BorrowingResponse;
import com.bps.library.entity.Borrowing;
import com.bps.library.entity.Literature;
import com.bps.library.entity.User;
import com.bps.library.entity.enums.ActionType;
import com.bps.library.entity.enums.BorrowingStatus;
import com.bps.library.exception.BadRequestException;
import com.bps.library.exception.ResourceNotFoundException;
import com.bps.library.exception.UnauthorizedException;
import com.bps.library.repository.BorrowingRepository;
import com.bps.library.repository.LiteratureRepository;
import com.bps.library.util.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BorrowingService {

    private final BorrowingRepository borrowingRepository;
    private final LiteratureRepository literatureRepository;
    private final SecurityUtils securityUtils;
    private final AuditLogService auditLogService;

    @Transactional
    public BorrowingResponse createBorrowing(BorrowingCreateRequest request,
                                             HttpServletRequest httpRequest) {
        User currentUser = securityUtils.getCurrentUser();
        Literature literature = literatureRepository.findById(request.getLiteratureId())
                .orElseThrow(() -> new ResourceNotFoundException("Literatur tidak ditemukan"));

        // Check access to literature
        if (!literature.isAccessibleBy(currentUser)) {
            throw new UnauthorizedException("Anda tidak memiliki akses ke literatur ini");
        }

        // Check if there's pending borrowing
        List<Borrowing> pendingBorrowings = borrowingRepository
                .findByUserAndStatus(currentUser, BorrowingStatus.DIAJUKAN);

        boolean hasPendingForSameLiterature = pendingBorrowings.stream()
                .anyMatch(b -> b.getLiterature().getId().equals(literature.getId()));

        if (hasPendingForSameLiterature) {
            throw new BadRequestException("Anda sudah memiliki pengajuan peminjaman untuk literatur ini");
        }

        Borrowing borrowing = Borrowing.builder()
                .user(currentUser)
                .literature(literature)
                .status(BorrowingStatus.DIAJUKAN)
                .keterangan(request.getKeterangan())
                .build();

        borrowing = borrowingRepository.save(borrowing);

        // Log activity
        auditLogService.logAction(
                currentUser.getId(),
                ActionType.CREATE_BORROWING,
                "Borrowing",
                borrowing.getId(),
                "Mengajukan peminjaman: " + literature.getJudul(),
                httpRequest
        );

        return BorrowingResponse.fromEntity(borrowing);
    }

    public BorrowingResponse getBorrowingById(Long id) {
        User currentUser = securityUtils.getCurrentUser();
        Borrowing borrowing = borrowingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Peminjaman tidak ditemukan"));

        // Only owner, admin, or petugas can view
        if (!currentUser.isAdmin() && !currentUser.isPetugas() &&
                !borrowing.getUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("Anda tidak memiliki akses ke peminjaman ini");
        }

        return BorrowingResponse.fromEntity(borrowing);
    }

    public List<BorrowingResponse> getMyBorrowings() {
        User currentUser = securityUtils.getCurrentUser();

        return borrowingRepository.findByUser(currentUser).stream()
                .map(BorrowingResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public List<BorrowingResponse> getAllBorrowings() {
        User currentUser = securityUtils.getCurrentUser();

        // Only admin and petugas can view all
        if (!currentUser.isAdmin() && !currentUser.isPetugas()) {
            throw new UnauthorizedException("Anda tidak memiliki akses");
        }

        List<Borrowing> borrowings;
        if (currentUser.isAdmin()) {
            borrowings = borrowingRepository.findAll();
        } else {
            // Petugas can only see borrowings from their unit
            borrowings = borrowingRepository.findByUnitKerja(currentUser.getUnitKerja());
        }

        return borrowings.stream()
                .map(BorrowingResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public List<BorrowingResponse> getPendingBorrowings() {
        User currentUser = securityUtils.getCurrentUser();

        if (!currentUser.isAdmin() && !currentUser.isPetugas()) {
            throw new UnauthorizedException("Anda tidak memiliki akses");
        }

        List<Borrowing> borrowings;
        if (currentUser.isAdmin()) {
            borrowings = borrowingRepository.findByStatus(BorrowingStatus.DIAJUKAN);
        } else {
            borrowings = borrowingRepository.findByStatusAndUnitKerja(
                    BorrowingStatus.DIAJUKAN, currentUser.getUnitKerja());
        }

        return borrowings.stream()
                .map(BorrowingResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public BorrowingResponse processBorrowing(Long id, BorrowingProcessRequest request,
                                              HttpServletRequest httpRequest) {
        User currentUser = securityUtils.getCurrentUser();
        Borrowing borrowing = borrowingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Peminjaman tidak ditemukan"));

        // Only admin and petugas can process
        if (!currentUser.isAdmin() && !currentUser.isPetugas()) {
            throw new UnauthorizedException("Hanya admin dan petugas yang dapat memproses peminjaman");
        }

        // Petugas can only process borrowings from their unit
        if (currentUser.isPetugas() &&
                !borrowing.getLiterature().getUnitPenerbit().equals(currentUser.getUnitKerja())) {
            throw new UnauthorizedException("Anda hanya dapat memproses peminjaman dari unit Anda");
        }

        if (!borrowing.canBeProcessed() && !request.getAction().equals("SELESAI")) {
            throw new BadRequestException("Peminjaman tidak dapat diproses");
        }

        ActionType actionType;
        String logMessage;

        switch (request.getAction().toUpperCase()) {
            case "SETUJUI":
                borrowing.setStatus(BorrowingStatus.DISETUJUI);
                borrowing.setTanggalPersetujuan(LocalDateTime.now());
                borrowing.setApprovedBy(currentUser);
                actionType = ActionType.APPROVE_BORROWING;
                logMessage = "Menyetujui peminjaman";
                break;

            case "TOLAK":
                borrowing.setStatus(BorrowingStatus.DITOLAK);
                borrowing.setAlasanPenolakan(request.getAlasanPenolakan());
                borrowing.setApprovedBy(currentUser);
                actionType = ActionType.REJECT_BORROWING;
                logMessage = "Menolak peminjaman";
                break;

            case "SELESAI":
                if (borrowing.getStatus() != BorrowingStatus.DISETUJUI) {
                    throw new BadRequestException("Hanya peminjaman yang disetujui yang dapat diselesaikan");
                }
                borrowing.setStatus(BorrowingStatus.SELESAI);
                borrowing.setTanggalSelesai(LocalDateTime.now());
                actionType = ActionType.COMPLETE_BORROWING;
                logMessage = "Menyelesaikan peminjaman";
                break;

            default:
                throw new BadRequestException("Aksi tidak valid");
        }

        borrowing = borrowingRepository.save(borrowing);

        // Log activity
        auditLogService.logAction(
                currentUser.getId(),
                actionType,
                "Borrowing",
                borrowing.getId(),
                logMessage + ": " + borrowing.getLiterature().getJudul(),
                httpRequest
        );

        return BorrowingResponse.fromEntity(borrowing);
    }
}