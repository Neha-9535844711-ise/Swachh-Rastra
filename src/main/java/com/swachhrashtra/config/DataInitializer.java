package com.swachhrashtra.config;


import com.swachhrashtra.model.*;
import com.swachhrashtra.repository.UserRepository;
import com.swachhrashtra.repository.VechileScheduleRepository;
import com.swachhrashtra.repository.VechileStatusRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final VechileScheduleRepository scheduleRepository;
    private final VechileStatusRepository statusRepository;
    private final PasswordEncoder passwordEncoder;

    private static final List<String> LOCALITIES = List.of(
            "Koramangala", "Indiranagar", "Whitefield", "Jayanagar",
            "HSR Layout", "Malleswaram", "BTM Layout", "Yelahanka"
    );

    @Override
    public void run(String... args) {
        seedAdmin();
        seedVehicleSchedule();
        seedVehicleStatuses();
    }

    private void seedAdmin() {
        String adminEmail = "admin@bbmp.gov.in";
        if (!userRepository.existsByEmail(adminEmail)) {
            User admin = User.builder()
                    .fullName("BBMP Administrator")
                    .email(adminEmail)
                    .phone("9900000000")
                    .password(passwordEncoder.encode("Admin@123"))
                    .role(Role.ADMIN)
                    .enabled(true)
                    .build();
            userRepository.save(admin);
            log.info("Seeded default admin account -> email: {} / password: Admin@123", adminEmail);
        }
    }

    private void seedVehicleSchedule() {
        if (scheduleRepository.count() > 0) {
            return;
        }
        int vehicleCounter = 1;
        for (String locality : LOCALITIES) {
            String vehicleCode = "BBMP-WC-" + String.format("%03d", vehicleCounter++);
            scheduleRepository.save(VechileSchedule.builder()
                    .locality(locality).vehicleCode(vehicleCode)
                    .dayOfWeek(DayOfWeek.MONDAY).scheduledTime(LocalTime.of(7, 30)).build());
            scheduleRepository.save(VechileSchedule.builder()
                    .locality(locality).vehicleCode(vehicleCode)
                    .dayOfWeek(DayOfWeek.WEDNESDAY).scheduledTime(LocalTime.of(7, 30)).build());
            scheduleRepository.save(VechileSchedule.builder()
                    .locality(locality).vehicleCode(vehicleCode)
                    .dayOfWeek(DayOfWeek.FRIDAY).scheduledTime(LocalTime.of(7, 30)).build());
        }
        log.info("Seeded hardcoded vehicle schedule for {} localities", LOCALITIES.size());
    }

    private void seedVehicleStatuses() {
        if (statusRepository.count() > 0) {
            return;
        }
        int vehicleCounter = 1;
        for (String locality : LOCALITIES) {
            String vehicleCode = "BBMP-WC-" + String.format("%03d", vehicleCounter++);
            statusRepository.save(VechileStatus.builder()
                    .locality(locality)
                    .vehicleCode(vehicleCode)
                    .status(VechileStatusType.SCHEDULED)
                    .build());
        }
    }
}