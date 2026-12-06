package com.swachhrashtra.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "vehicle_status", uniqueConstraints = @UniqueConstraint(columnNames = "locality"))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VechileStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String locality;

    @Column(nullable = false, length = 50)
    private String vehicleCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private VechileStatusType status = VechileStatusType.SCHEDULED;

    @Column(nullable = false)
    private LocalDateTime lastUpdated;

    @PrePersist
    @PreUpdate
    protected void touch() {
        this.lastUpdated = LocalDateTime.now();
    }
}