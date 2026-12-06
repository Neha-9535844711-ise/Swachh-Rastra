package com.swachhrashtra.service;

import com.swachhrashtra.model.VechileStatus;
import com.swachhrashtra.repository.VechileStatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
public class VechileSimulatorScheduler {

    private final VechileStatusRepository statusRepository;
    private final Random random = new Random();

    @Scheduled(fixedRate = 120_000)
    @Transactional
    public void simulateMovement() {
        LocalTime now = LocalTime.now();
        if (now.isBefore(LocalTime.of(6, 0)) || now.isAfter(LocalTime.of(20, 0))) {
            return;
        }

        List<VechileStatus> all = statusRepository.findAllByOrderByLocalityAsc();
        if (all.isEmpty()) {
            return;
        }

        VechileStatus pick = all.get(random.nextInt(all.size()));
        pick.setStatus(next(pick.getStatus()));
        statusRepository.save(pick);
    }

    private com.swachhrashtra.model.VechileStatusType next(com.swachhrashtra.model.VechileStatusType current) {
        return switch (current) {
            case SCHEDULED -> com.swachhrashtra.model.VechileStatusType.EN_ROUTE;
            case EN_ROUTE -> com.swachhrashtra.model.VechileStatusType.ARRIVED;
            case ARRIVED -> com.swachhrashtra.model.VechileStatusType.COMPLETED;
            case COMPLETED -> com.swachhrashtra.model.VechileStatusType.SCHEDULED;
        };
    }
}