package com.swachhrashtra.repository;


import com.swachhrashtra.model.GarbageReport;
import com.swachhrashtra.model.ReportStatus;
import com.swachhrashtra.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface GarbageReportRepository extends JpaRepository<GarbageReport, Long> {

    List<GarbageReport> findByReportedByOrderByCreatedAtDesc(User reportedBy);

    List<GarbageReport> findByStatusOrderByUrgencyDescCreatedAtAsc(ReportStatus status);

    List<GarbageReport> findAllByOrderByUrgencyDescCreatedAtAsc();

    long countByStatus(ReportStatus status);

    long countByLocalityIgnoreCase(String locality);

    @Query("""
            SELECT r.locality AS locality, COUNT(r) AS total,
                   SUM(CASE WHEN r.status = 'PENDING' THEN 1 ELSE 0 END) AS pending
            FROM GarbageReport r
            GROUP BY r.locality
            ORDER BY total DESC
            """)
    List<LocalityStatRow> findLocalityStats();

    interface LocalityStatRow {
        String getLocality();
        Long getTotal();
        Long getPending();
    }

    @Query("SELECT DISTINCT r.locality FROM GarbageReport r ORDER BY r.locality")
    List<String> findDistinctLocalities();

    @Query("SELECT r FROM GarbageReport r WHERE " +
           "(:status IS NULL OR r.status = :status) AND " +
           "(:locality IS NULL OR r.locality = :locality) " +
           "ORDER BY r.urgency DESC, r.createdAt ASC")
    List<GarbageReport> findFiltered(@Param("status") ReportStatus status,
                                      @Param("locality") String locality);
}