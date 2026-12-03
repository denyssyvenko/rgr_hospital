package com.example.hospital.service;

import com.example.hospital.entity.Indicator;
import com.example.hospital.exception.NotFoundException;
import com.example.hospital.repository.IndicatorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class IndicatorService {

    private final IndicatorRepository indicatorRepository;
    private final PatientService patientService;

    public List<Indicator> getIndicatorsByPatientId(Long patientId) {
        log.info("Fetching indicators of patient {}", patientId);
        return indicatorRepository.findByPatientIdOrderByMeasuredAtDesc(patientId);
    }

    public Indicator getIndicatorById(Long id) {
        return indicatorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Показники з id " + id + " не знайдено"));
    }

    public void saveIndicator(Indicator indicator, Long patientId) {
        indicator.setPatient(patientService.getPatientById(patientId));
        log.info("Creating indicator: {}", indicator);
        indicatorRepository.save(indicator);
    }

    public Indicator updateIndicator(Long id, Indicator data) {
        Indicator indicator = getIndicatorById(id);
        indicator.setMeasuredAt(data.getMeasuredAt());
        indicator.setTemperature(data.getTemperature());
        indicator.setPressure(data.getPressure());
        indicator.setPulse(data.getPulse());
        log.info("Updating indicator: {}", indicator);
        return indicatorRepository.save(indicator);
    }

    public void deleteIndicator(Long id) {
        log.warn("Deleting indicator with id: {}", id);
        indicatorRepository.delete(getIndicatorById(id));
    }
}
