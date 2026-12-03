package com.example.hospital.service;

import com.example.hospital.entity.Department;
import com.example.hospital.exception.NotFoundException;
import com.example.hospital.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    public List<Department> getAllDepartments() {
        log.info("Fetching all departments");
        return departmentRepository.findAll();
    }

    public Department getDepartmentById(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Відділення з id " + id + " не знайдено"));
    }

    public void saveDepartment(Department department) {
        log.info("Creating department: {}", department);
        departmentRepository.save(department);
    }

    public void updateDepartment(Long id, Department data) {
        Department department = getDepartmentById(id);
        department.setName(data.getName());
        department.setBedsCount(data.getBedsCount());
        log.info("Updating department: {}", department);
        departmentRepository.save(department);
    }

    public void deleteDepartment(Long id) {
        log.warn("Deleting department with id: {}", id);
        departmentRepository.delete(getDepartmentById(id));
    }
}
