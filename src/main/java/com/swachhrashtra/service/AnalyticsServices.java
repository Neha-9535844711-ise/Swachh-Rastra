package com.swachhrashtra.service;

import com.swachhrashtra.repository.GarbageReportRepository;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsServices {

    private final GarbageReportRepository reportRepository;

    public List<LocalityStat> getHighWasteZones() {
        List<GarbageReportRepository.LocalityStatRow> rows = reportRepository.findLocalityStats();

        long max = rows.stream().mapToLong(GarbageReportRepository.LocalityStatRow::getTotal).max().orElse(1);

        return rows.stream()
                .map(r -> new LocalityStat(
                        r.getLocality(),
                        r.getTotal(),
                        r.getPending(),
                        rank(r.getTotal(), max)
                ))
                .collect(Collectors.toList());
    }

    private String rank(long total, long max) {
        double ratio = max == 0 ? 0 : (double) total / max;
        if (ratio >= 0.75) return "CRITICAL";
        if (ratio >= 0.4) return "HIGH";
        if (ratio >= 0.15) return "MODERATE";
        return "LOW";
    }

    @Data
    @AllArgsConstructor
    public static class LocalityStat {
        private String locality;
        private Long total;
        private Long pending;
        private String rank;
    }
}