package com.bps.library.service;

import com.bps.library.dto.request.LiteratureCreateRequest;
import com.bps.library.dto.request.LiteratureUpdateRequest;
import com.bps.library.dto.response.LiteratureResponse;
import com.bps.library.entity.Literature;
import com.bps.library.entity.User;
import com.bps.library.entity.enums.ActionType;
import com.bps.library.exception.BadRequestException;
import com.bps.library.exception.ResourceNotFoundException;
import com.bps.library.exception.UnauthorizedException;
import com.bps.library.repository.LiteratureRepository;
import com.bps.library.util.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LiteratureService {

    private final LiteratureRepository literatureRepository;
    private final SecurityUtils securityUtils;
    private final AuditLogService auditLogService;

    @Transactional
    public LiteratureResponse createLiterature(LiteratureCreateRequest request,
                                               HttpServletRequest httpRequest) {
        User currentUser = securityUtils.getCurrentUser();

        // Only admin and petugas can create literature
        if (!currentUser.isAdmin() && !currentUser.isPetugas()) {
            throw new UnauthorizedException("Hanya admin dan petugas yang dapat membuat literatur");
        }

        Literature literature = Literature.builder()
                .judul(request.getJudul())
                .deskripsi(request.getDeskripsi())
                .kategori(request.getKategori())
                .tahun(request.getTahun())
                .tingkatKerahasiaan(request.getTingkatKerahasiaan())
                .unitPenerbit(request.getUnitPenerbit())
                .fileUrl(request.getFileUrl())
                .metadataKegiatan(request.getMetadataKegiatan())
                .creator(currentUser)
                .downloadCount(0)
                .build();

        literature = literatureRepository.save(literature);

        // Log activity
        auditLogService.logAction(
                currentUser.getId(),
                ActionType.CREATE_LITERATURE,
                "Literature",
                literature.getId(),
                "Membuat literatur: " + literature.getJudul(),
                httpRequest
        );

        return LiteratureResponse.fromEntity(literature);
    }

    public LiteratureResponse getLiteratureById(Long id) {
        User currentUser = securityUtils.getCurrentUser();
        Literature literature = literatureRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Literatur tidak ditemukan"));

        // Check access permission
        if (!literature.isAccessibleBy(currentUser)) {
            throw new UnauthorizedException("Anda tidak memiliki akses ke literatur ini");
        }

        return LiteratureResponse.fromEntity(literature);
    }

    public List<LiteratureResponse> getAllLiteratures() {
        User currentUser = securityUtils.getCurrentUser();

        return literatureRepository.findAll().stream()
                .filter(lit -> lit.isAccessibleBy(currentUser))
                .map(LiteratureResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public List<LiteratureResponse> searchLiteratures(String keyword) {
        User currentUser = securityUtils.getCurrentUser();

        return literatureRepository.searchByKeyword(keyword).stream()
                .filter(lit -> lit.isAccessibleBy(currentUser))
                .map(LiteratureResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public List<LiteratureResponse> getLiteraturesByCategory(String category) {
        User currentUser = securityUtils.getCurrentUser();

        return literatureRepository.findByKategori(category).stream()
                .filter(lit -> lit.isAccessibleBy(currentUser))
                .map(LiteratureResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public List<LiteratureResponse> getLiteraturesByYear(Integer year) {
        User currentUser = securityUtils.getCurrentUser();

        return literatureRepository.findByTahun(year).stream()
                .filter(lit -> lit.isAccessibleBy(currentUser))
                .map(LiteratureResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public List<LiteratureResponse> getTopDownloadedLiteratures() {
        User currentUser = securityUtils.getCurrentUser();

        return literatureRepository.findTopDownloaded().stream()
                .filter(lit -> lit.isAccessibleBy(currentUser))
                .limit(10)
                .map(LiteratureResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public LiteratureResponse updateLiterature(Long id, LiteratureUpdateRequest request,
                                               HttpServletRequest httpRequest) {
        User currentUser = securityUtils.getCurrentUser();
        Literature literature = literatureRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Literatur tidak ditemukan"));

        // Only creator, admin, or petugas from same unit can update
        boolean canUpdate = currentUser.isAdmin() ||
                literature.getCreator().getId().equals(currentUser.getId()) ||
                (currentUser.isPetugas() &&
                        currentUser.getUnitKerja().equals(literature.getUnitPenerbit()));

        if (!canUpdate) {
            throw new UnauthorizedException("Anda tidak memiliki akses untuk mengubah literatur ini");
        }

        // Update fields
        if (request.getJudul() != null) literature.setJudul(request.getJudul());
        if (request.getDeskripsi() != null) literature.setDeskripsi(request.getDeskripsi());
        if (request.getKategori() != null) literature.setKategori(request.getKategori());
        if (request.getTahun() != null) literature.setTahun(request.getTahun());
        if (request.getTingkatKerahasiaan() != null)
            literature.setTingkatKerahasiaan(request.getTingkatKerahasiaan());
        if (request.getUnitPenerbit() != null)
            literature.setUnitPenerbit(request.getUnitPenerbit());
        if (request.getFileUrl() != null) literature.setFileUrl(request.getFileUrl());
        if (request.getMetadataKegiatan() != null)
            literature.setMetadataKegiatan(request.getMetadataKegiatan());

        literature = literatureRepository.save(literature);

        // Log activity
        auditLogService.logAction(
                currentUser.getId(),
                ActionType.UPDATE_LITERATURE,
                "Literature",
                literature.getId(),
                "Update literatur: " + literature.getJudul(),
                httpRequest
        );

        return LiteratureResponse.fromEntity(literature);
    }

    @Transactional
    public void deleteLiterature(Long id, HttpServletRequest httpRequest) {
        User currentUser = securityUtils.getCurrentUser();
        Literature literature = literatureRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Literatur tidak ditemukan"));

        // Only admin can delete
        if (!currentUser.isAdmin()) {
            throw new UnauthorizedException("Hanya admin yang dapat menghapus literatur");
        }

        // Log activity before delete
        auditLogService.logAction(
                currentUser.getId(),
                ActionType.DELETE_LITERATURE,
                "Literature",
                literature.getId(),
                "Hapus literatur: " + literature.getJudul(),
                httpRequest
        );

        literatureRepository.delete(literature);
    }

    @Transactional
    public void incrementDownloadCount(Long id, HttpServletRequest httpRequest) {
        User currentUser = securityUtils.getCurrentUser();
        Literature literature = literatureRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Literatur tidak ditemukan"));

        // Check access
        if (!literature.isAccessibleBy(currentUser)) {
            throw new UnauthorizedException("Anda tidak memiliki akses ke literatur ini");
        }

        literature.incrementDownloadCount();
        literatureRepository.save(literature);

        // Log download
        auditLogService.logAction(
                currentUser.getId(),
                ActionType.DOWNLOAD_DOCUMENT,
                "Literature",
                literature.getId(),
                "Download dokumen: " + literature.getJudul(),
                httpRequest
        );
    }
}