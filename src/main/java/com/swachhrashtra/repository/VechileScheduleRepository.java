package com.swachhrashtra.repository;

import com.swachhrashtra.model.VechileSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.util.List;

public interface VechileScheduleRepository extends JpaRepository<VechileSchedule, Long> {
    List<VechileSchedule> findByDayOfWeekOrderByScheduledTimeAsc(DayOfWeek dayOfWeek);
    List<VechileSchedule> findByLocalityIgnoreCaseOrderByDayOfWeekAsc(String locality);
    long count();
}