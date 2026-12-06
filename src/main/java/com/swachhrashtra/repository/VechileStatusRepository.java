package com.swachhrashtra.repository;

import com.swachhrashtra.model.VechileStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VechileStatusRepository extends JpaRepository<VechileStatus, Long> {
    Optional<VechileStatus> findByLocalityIgnoreCase(String locality);
    List<VechileStatus> findAllByOrderByLocalityAsc();
}