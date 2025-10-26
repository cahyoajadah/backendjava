package com.bps.library.service;

import com.bps.library.dto.request.LiteratureRequestProcessRequest;
import com.bps.library.dto.request.NewLiteratureRequest;
import com.bps.library.dto.response.LiteratureRequestResponse;
import com.bps.library.entity.LiteratureRequest;
import com.bps.library.entity.User;
import com.bps.library.entity.enums.ActionType;
import com.bps.library.entity.enums.RequestStatus;
import com.bps.library.exception.BadRequestException;
import com.bps.library.exception.ResourceNotFoundException;
import com.bps.library.exception.UnauthorizedException;
import com.bps.library.repository.LiteratureRequestRepository;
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
public class LiteratureRequestService {

    private final LiteratureRequestRepository requestRepository;
    private final SecurityUtils securityUtils;
    private final AuditLogService auditLogService;

    @Transactional
    public LiteratureRequestResponse createRequest(NewLiteratureRequest request,
                                                   HttpServletRequest httpRequest) {
        User currentUser = securityUtils.getCurrentUser();

        LiteratureRequest literatureRequest = LiteratureRequest.builder()
                .user(currentUser)
                .judulLiteratur(request.getJudulLiteratur())
                .deskripsi(request.getDeskripsi())
                .kategoriDiinginkan(request.getKategoriDiinginkan())
                .tahunDiinginkan(request.getTahunDiinginkan())
                .alasanPermintaan(request.getAlasanPermintaan())
                .status(RequestStatus.DIAJUKAN)
                .build();

        literatureRequest = requestRepository.save(literatureRequest);

        // Log activity
        auditLogService.logAction(
                currentUser.getId(),
                ActionType.CREATE_REQUEST,
                "LiteratureRequest",
                literatureRequest.getId(),
                "Mengajukan permintaan literatur: " + literatureRequest.getJudulLiteratur(),
                httpRequest
        );

        return LiteratureRequestResponse.fromEntity(literatureRequest);
    }

    public LiteratureRequestResponse getRequestById(Long id) {
        User currentUser = securityUtils.getCurrentUser();
        LiteratureRequest request = requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permintaan tidak ditemukan"));

        // Only owner, admin, or petugas can view
        if (!currentUser.isAdmin() && !currentUser.isPetugas() &&
                !request.getUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("Anda tidak memiliki akses ke permintaan ini");
        }

        return LiteratureRequestResponse.fromEntity(request);
    }

    public List<LiteratureRequestResponse> getMyRequests() {
        User currentUser = securityUtils.getCurrentUser();

        return requestRepository.findByUser(currentUser).stream()
                .map(LiteratureRequestResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public List<LiteratureRequestResponse> getAllRequests() {
        User currentUser = securityUtils.getCurrentUser();

        // Only admin and petugas can view all
        if (!currentUser.isAdmin() && !currentUser.isPetugas()) {
            throw new UnauthorizedException("Anda tidak memiliki akses");
        }

        List<LiteratureRequest> requests;
        if (currentUser.isAdmin()) {
            requests = requestRepository.findAll();
        } else {
            // Petugas can only see requests from their unit
            requests = requestRepository.findByUnitKerja(currentUser.getUnitKerja());
        }

        return requests.stream()
                .map(LiteratureRequestResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public List<LiteratureRequestResponse> getPendingRequests() {
        User currentUser = securityUtils.getCurrentUser();

        if (!currentUser.isAdmin() && !currentUser.isPetugas()) {
            throw new UnauthorizedException("Anda tidak memiliki akses");
        }

        return requestRepository.findByStatus(RequestStatus.DIAJUKAN).stream()
                .map(LiteratureRequestResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public LiteratureRequestResponse processRequest(Long id, LiteratureRequestProcessRequest request,
                                                    HttpServletRequest httpRequest) {
        User currentUser = securityUtils.getCurrentUser();
        LiteratureRequest literatureRequest = requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permintaan tidak ditemukan"));

        // Only admin and petugas can process
        if (!currentUser.isAdmin() && !currentUser.isPetugas()) {
            throw new UnauthorizedException("Hanya admin dan petugas yang dapat memproses permintaan");
        }

        if (literatureRequest.getStatus() != RequestStatus.DIAJUKAN) {
            throw new BadRequestException("Permintaan sudah diproses");
        }

        ActionType actionType;
        String logMessage;

        switch (request.getAction().toUpperCase()) {
            case "SETUJUI":
                literatureRequest.setStatus(RequestStatus.DISETUJUI);
                actionType = ActionType.APPROVE_REQUEST;
                logMessage = "Menyetujui permintaan literatur";
                break;

            case "TOLAK":
                literatureRequest.setStatus(RequestStatus.DITOLAK);
                actionType = ActionType.REJECT_REQUEST;
                logMessage = "Menolak permintaan literatur";
                break;

            default:
                throw new BadRequestException("Aksi tidak valid");
        }

        literatureRequest.setCatatanAdmin(request.getCatatanAdmin());
        literatureRequest.setTanggalProses(LocalDateTime.now());
        literatureRequest.setProcessedBy(currentUser);

        literatureRequest = requestRepository.save(literatureRequest);

        // Log activity
        auditLogService.logAction(
                currentUser.getId(),
                actionType,
                "LiteratureRequest",
                literatureRequest.getId(),
                logMessage + ": " + literatureRequest.getJudulLiteratur(),
                httpRequest
        );

        return LiteratureRequestResponse.fromEntity(literatureRequest);
    }
}