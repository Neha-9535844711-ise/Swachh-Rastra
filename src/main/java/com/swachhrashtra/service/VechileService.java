package com.swachhrashtra.service;

import com.swachhrashtra.model.VechileSchedule;
import com.swachhrashtra.model.VechileStatus;
import com.swachhrashtra.model.VechileStatusType;
import com.swachhrashtra.repository.VechileScheduleRepository;
import com.swachhrashtra.repository.VechileStatusRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class VechileService {

    private final VechileScheduleRepository scheduleRepository;
    private final VechileStatusRepository statusRepository;

    public VechileService(
            VechileScheduleRepository scheduleRepository,
            VechileStatusRepository statusRepository) {

        this.scheduleRepository = scheduleRepository;
        this.statusRepository = statusRepository;
    }

    public List<VechileSchedule> getTodaysSchedule() {

        DayOfWeek today = LocalDateTime.now().getDayOfWeek();

        return scheduleRepository.findByDayOfWeekOrderByScheduledTimeAsc(today);
    }

    public List<VechileStatus> getAllLiveStatuses() {

        return statusRepository.findAllByOrderByLocalityAsc();
    }

    public VechileStatus getStatusForLocality(String locality) {

        return statusRepository.findByLocalityIgnoreCase(locality)
                .orElseGet(() -> {

                    VechileStatus status = new VechileStatus();

                    status.setLocality(locality);
                    status.setVehicleCode("UNASSIGNED");
                    status.setStatus(VechileStatusType.SCHEDULED);

                    return status;
                });
    }

    @Transactional
    public VechileStatus advanceStatus(String locality, String vehicleCode) {

        VechileStatus status = statusRepository.findByLocalityIgnoreCase(locality)
                .orElseGet(() -> {

                    VechileStatus newStatus = new VechileStatus();

                    newStatus.setLocality(locality);
                    newStatus.setVehicleCode(vehicleCode);
                    newStatus.setStatus(VechileStatusType.SCHEDULED);

                    return newStatus;
                });

        status.setVehicleCode(vehicleCode);
        status.setStatus(nextStage(status.getStatus()));

        return statusRepository.save(status);
    }

    @Transactional
    public VechileStatus setStatus(
            String locality,
            String vehicleCode,
            VechileStatusType type) {

        VechileStatus status = statusRepository.findByLocalityIgnoreCase(locality)
                .orElseGet(() -> {

                    VechileStatus newStatus = new VechileStatus();

                    newStatus.setLocality(locality);

                    return newStatus;
                });

        status.setVehicleCode(vehicleCode);
        status.setStatus(type);

        return statusRepository.save(status);
    }

    private VechileStatusType nextStage(VechileStatusType current) {

        return switch (current) {

            case SCHEDULED -> VechileStatusType.EN_ROUTE;

            case EN_ROUTE -> VechileStatusType.ARRIVED;

            case ARRIVED -> VechileStatusType.COMPLETED;

            case COMPLETED -> VechileStatusType.SCHEDULED;
        };
    }
}