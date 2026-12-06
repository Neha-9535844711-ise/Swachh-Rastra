package com.swachhrashtra.controller;

import com.swachhrashtra.dto.ReportRequest;
import com.swachhrashtra.model.GarbageReport;
import com.swachhrashtra.model.User;
import com.swachhrashtra.service.ReportService;
import com.swachhrashtra.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportApiContoller {

    private final ReportService reportService;
    private final UserService userService;

    @PostMapping(value = "", consumes = {"multipart/form-data"})
    @PreAuthorize("hasRole('CITIZEN')")
    public ResponseEntity<?> createReport(@Valid @ModelAttribute ReportRequest request,
                                           BindingResult bindingResult,
                                           Authentication authentication) {
        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            bindingResult.getFieldErrors().forEach(e -> errors.put(e.getField(), e.getDefaultMessage()));
            return ResponseEntity.badRequest().body(Map.of("errors", errors));
        }
        User citizen = userService.getCurrentUser(authentication);
        GarbageReport saved = reportService.createReport(request, citizen);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(saved));
    }

    @PatchMapping("/{id}/in-progress")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> markInProgress(@PathVariable Long id, Authentication authentication) {
        User worker = userService.getCurrentUser(authentication);
        GarbageReport updated = reportService.markInProgress(id, worker);
        return ResponseEntity.ok(toDto(updated));
    }

    @PatchMapping("/{id}/clear")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> markCleared(@PathVariable Long id, Authentication authentication) {
        User worker = userService.getCurrentUser(authentication);
        GarbageReport updated = reportService.markCleared(id, worker);
        return ResponseEntity.ok(toDto(updated));
    }

    @GetMapping("")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> listReports(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String locality) {
        var statusEnum = (status == null || status.isBlank()) ? null : com.swachhrashtra.model.ReportStatus.valueOf(status);
        List<GarbageReport> reports = reportService.getFiltered(statusEnum, locality);
        return ResponseEntity.ok(reports.stream().map(this::toDto).collect(Collectors.toList()));
    }

    private Map<String, Object> toDto(GarbageReport r) {
        Map<String, Object> dto = new HashMap<>();
        dto.put("id", r.getId());
        dto.put("locality", r.getLocality());
        dto.put("locationText", r.getLocationText());
        dto.put("description", r.getDescription());
        dto.put("imageUrl", r.getImageUrl());
        dto.put("urgency", r.getUrgency().name());
        dto.put("status", r.getStatus().name());
        dto.put("reportedBy", r.getReportedBy().getFullName());
        dto.put("createdAt", r.getCreatedAt().toString());
        dto.put("clearedBy", r.getClearedBy() != null ? r.getClearedBy().getFullName() : null);
        return dto;
    }
}