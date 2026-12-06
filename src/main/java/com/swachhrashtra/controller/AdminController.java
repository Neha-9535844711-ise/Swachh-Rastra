package com.swachhrashtra.controller;

import com.swachhrashtra.model.GarbageReport;
import com.swachhrashtra.model.ReportStatus;
import com.swachhrashtra.repository.GarbageReportRepository;
import com.swachhrashtra.service.AnalyticsServices;
import com.swachhrashtra.service.ReportService;
import com.swachhrashtra.service.VechileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class AdminController {

    private final ReportService reportService;
    private final AnalyticsServices analyticsService;
    private final VechileService vehicleService;
    private final GarbageReportRepository garbageReportRepository;


    // =========================================================
    // ADMIN DASHBOARD
    // =========================================================

    @GetMapping("/admin/dashboard")
    public String dashboard(
            @RequestParam(required = false) ReportStatus status,
            @RequestParam(required = false) String locality,
            Model model) {

        List<GarbageReport> reports =
                reportService.getFiltered(status, locality);

        model.addAttribute("reports", reports);

        model.addAttribute(
                "localities",
                reportService.getAllLocalities()
        );

        model.addAttribute(
                "statuses",
                ReportStatus.values()
        );

        model.addAttribute(
                "selectedStatus",
                status
        );

        model.addAttribute(
                "selectedLocality",
                locality
        );

        // Statistics

        model.addAttribute(
                "totalCount",
                reportService.countAll()
        );

        model.addAttribute(
                "pendingCount",
                reportService.countByStatus(
                        ReportStatus.PENDING
                )
        );

        model.addAttribute(
                "inProgressCount",
                reportService.countByStatus(
                        ReportStatus.IN_PROGRESS
                )
        );

        model.addAttribute(
                "clearedCount",
                reportService.countByStatus(
                        ReportStatus.CLEARED
                )
        );

        return "admin/dashboard";
    }


    // =========================================================
    // MARK COMPLAINT AS CLEARED
    // =========================================================

    @PostMapping("/admin/reports/{id}/clear")
    public String clearReport(@PathVariable Long id) {

        GarbageReport report =
                garbageReportRepository.findById(id)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Report not found: " + id
                                )
                        );

        // Change status to CLEARED
        report.setStatus(ReportStatus.CLEARED);

        // Save the time when complaint was cleared
        report.setClearedAt(LocalDateTime.now());

        // Save changes to database
        garbageReportRepository.save(report);

        // Go back to dashboard
        return "redirect:/admin/dashboard";
    }


    // =========================================================
    // ADMIN ANALYTICS
    // =========================================================

    @GetMapping("/admin/analytics")
    public String analytics(Model model) {

        model.addAttribute(
                "localityStats",
                analyticsService.getHighWasteZones()
        );

        model.addAttribute(
                "totalCount",
                reportService.countAll()
        );

        model.addAttribute(
                "pendingCount",
                reportService.countByStatus(
                        ReportStatus.PENDING
                )
        );

        model.addAttribute(
                "clearedCount",
                reportService.countByStatus(
                        ReportStatus.CLEARED
                )
        );

        return "admin/analytics";
    }


    // =========================================================
    // ADMIN VEHICLE STATUS
    // =========================================================

    @GetMapping("/admin/vehicles")
    public String vehicles(Model model) {

        model.addAttribute(
                "liveStatuses",
                vehicleService.getAllLiveStatuses()
        );

        model.addAttribute(
                "todaysSchedule",
                vehicleService.getTodaysSchedule()
        );

        return "admin/vehicle-status";
    }

}