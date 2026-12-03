package com.example.hospital.repository;

import com.example.hospital.entity.Indicator;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IndicatorRepository extends JpaRepository<Indicator, Long> {
    List<Indicator> findByPatientIdOrderByMeasuredAtDesc(Long patientId);
}
