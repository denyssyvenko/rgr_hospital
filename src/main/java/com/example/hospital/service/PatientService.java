package com.example.hospital.service;

import com.example.hospital.entity.Patient;
import com.example.hospital.exception.NotFoundException;
import com.example.hospital.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PatientService {

    private final PatientRepository patientRepository;
    private final DepartmentService departmentService;

    public List<Patient> getPatientsByDepartmentId(Long departmentId) {
        log.info("Fetching patients of department {}", departmentId);
        return patientRepository.findByDepartmentIdOrderByLastName(departmentId);
    }

    public Patient getPatientById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Хворого з id " + id + " не знайдено"));
    }

    public void savePatient(Patient patient, Long departmentId) {
        patient.setDepartment(departmentService.getDepartmentById(departmentId));
        log.info("Creating patient: {}", patient);
        patientRepository.save(patient);
    }

    public Patient updatePatient(Long id, Patient data, Long departmentId) {
        Patient patient = getPatientById(id);
        patient.setLastName(data.getLastName());
        patient.setFirstName(data.getFirstName());
        patient.setBirthDate(data.getBirthDate());
        patient.setDepartment(departmentService.getDepartmentById(departmentId));
        log.info("Updating patient: {}", patient);
        return patientRepository.save(patient);
    }

    public void deletePatient(Long id) {
        log.warn("Deleting patient with id: {}", id);
        patientRepository.delete(getPatientById(id));
    }
}
