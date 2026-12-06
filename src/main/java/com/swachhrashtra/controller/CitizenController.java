package com.swachhrashtra.controller;

import com.swachhrashtra.dto.ReportRequest;
import com.swachhrashtra.model.GarbageReport;
import com.swachhrashtra.model.User;
import com.swachhrashtra.model.UrgencyLevel;
import com.swachhrashtra.service.ReportService;
import com.swachhrashtra.service.UserService;
import com.swachhrashtra.service.VechileService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class CitizenController {

    private final ReportService reportService;
    private final UserService userService;
    private final VechileService vehicleService;

    @GetMapping("/citizen/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User citizen = userService.getCurrentUser(authentication);
        List<GarbageReport> myReports = reportService.getReportsForCitizen(citizen);

        model.addAttribute("user", citizen);
        model.addAttribute("myReports", myReports);
        model.addAttribute("totalReports", myReports.size());
        model.addAttribute("pendingCount", myReports.stream().filter(r -> r.getStatus().name().equals("PENDING")).count());
        model.addAttribute("clearedCount", myReports.stream().filter(r -> r.getStatus().name().equals("CLEARED")).count());
        return "citizen/dashboard";
    }

    @GetMapping("/citizen/report-new")
    public String newReportForm(Model model) {
        model.addAttribute("reportRequest", new ReportRequest());
        model.addAttribute("urgencyLevels", UrgencyLevel.values());
        return "citizen/report-form";
    }

    @GetMapping("/citizen/vehicle-status")
    public String vehicleStatus(Model model) {
        model.addAttribute("liveStatuses", vehicleService.getAllLiveStatuses());
        return "citizen/vehicle-status";
    }
}