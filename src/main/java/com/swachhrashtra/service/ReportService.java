package com.swachhrashtra.service;

import com.swachhrashtra.dto.ReportRequest;
import com.swachhrashtra.model.GarbageReport;
import com.swachhrashtra.model.ReportStatus;
import com.swachhrashtra.model.User;
import com.swachhrashtra.repository.GarbageReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final GarbageReportRepository reportRepository;
    private final FileStorageService fileStorageService;

    @Transactional
    public GarbageReport createReport(ReportRequest request, User citizen) {
        String imageUrl = null;

        if (request.getImageFile() != null && !request.getImageFile().isEmpty()) {
            imageUrl = fileStorageService.store(request.getImageFile());
        } else if (request.getImageUrl() != null && !request.getImageUrl().isBlank()) {
            imageUrl = request.getImageUrl().trim();
        }

        GarbageReport report = GarbageReport.builder()
                .reportedBy(citizen)
                .locality(request.getLocality().trim())
                .locationText(request.getLocationText().trim())
                .description(request.getDescription())
                .imageUrl(imageUrl)
                .urgency(request.getUrgency())
                .status(ReportStatus.PENDING)
                .build();

        return reportRepository.save(report);
    }

    public List<GarbageReport> getReportsForCitizen(User citizen) {
        return reportRepository.findByReportedByOrderByCreatedAtDesc(citizen);
    }

    public List<GarbageReport> getAllSortedByUrgency() {
        return reportRepository.findAllByOrderByUrgencyDescCreatedAtAsc();
    }

    public List<GarbageReport> getFiltered(ReportStatus status, String locality) {
        return reportRepository.findFiltered(status, (locality == null || locality.isBlank()) ? null : locality);
    }

    public List<String> getAllLocalities() {
        return reportRepository.findDistinctLocalities();
    }

    @Transactional
    public GarbageReport markInProgress(Long reportId, User worker) {
        return updateStatus(reportId, ReportStatus.IN_PROGRESS, worker);
    }

    @Transactional
    public GarbageReport markCleared(Long reportId, User worker) {
        GarbageReport report = updateStatus(reportId, ReportStatus.CLEARED, worker);
        report.setClearedBy(worker);
        report.setClearedAt(java.time.LocalDateTime.now());
        return reportRepository.save(report);
    }

    private GarbageReport updateStatus(Long reportId, ReportStatus status, User worker) {
        GarbageReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new IllegalArgumentException("Report not found: " + reportId));
        report.setStatus(status);
        return reportRepository.save(report);
    }

    public long countByStatus(ReportStatus status) {
        return reportRepository.countByStatus(status);
    }

    public long countAll() {
        return reportRepository.count();
    }
}