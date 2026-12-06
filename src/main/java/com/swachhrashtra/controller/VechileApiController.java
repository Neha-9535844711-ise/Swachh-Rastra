package com.swachhrashtra.controller;
import com.swachhrashtra.model.VechileStatus;
import com.swachhrashtra.service.VechileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/vehicle")
@RequiredArgsConstructor
public class VechileApiController {

    private final VechileService vehicleService;

    @GetMapping("/status")
    public ResponseEntity<List<Map<String, Object>>> allStatuses() {
        List<VechileStatus> statuses = vehicleService.getAllLiveStatuses();
        return ResponseEntity.ok(statuses.stream().map(this::toDto).collect(Collectors.toList()));
    }

    @GetMapping("/status/{locality}")
    public ResponseEntity<Map<String, Object>> statusForLocality(@PathVariable String locality) {
        return ResponseEntity.ok(toDto(vehicleService.getStatusForLocality(locality)));
    }

    @PostMapping("/advance")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> advance(@RequestParam String locality,
                                                         @RequestParam String vehicleCode) {
        VechileStatus updated = vehicleService.advanceStatus(locality, vehicleCode);
        return ResponseEntity.ok(toDto(updated));
    }

    private Map<String, Object> toDto(VechileStatus v) {
        Map<String, Object> dto = new HashMap<>();
        dto.put("locality", v.getLocality());
        dto.put("vehicleCode", v.getVehicleCode());
        dto.put("status", v.getStatus().name());
        dto.put("lastUpdated", v.getLastUpdated() != null ? v.getLastUpdated().toString() : null);
        return dto;
    }
}