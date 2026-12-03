package com.example.hospital.controller;

import com.example.hospital.entity.Department;
import com.example.hospital.entity.Indicator;
import com.example.hospital.entity.Patient;
import com.example.hospital.service.DepartmentService;
import com.example.hospital.service.IndicatorService;
import com.example.hospital.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class MainController {

    private final DepartmentService departmentService;
    private final PatientService patientService;
    private final IndicatorService indicatorService;

    // Ім'я та ролі поточного користувача
    private void addUserInfo(Model model, Authentication authentication) {
        model.addAttribute("username", authentication.getName());
        String roles = authentication.getAuthorities().stream()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .collect(Collectors.joining(", "));
        model.addAttribute("roles", "[" + roles + "]");
    }

    @GetMapping("/")
    public String welcome(Model model, Authentication authentication) {
        if (authentication != null) {
            addUserInfo(model, authentication);
        }
        return "welcome";
    }

    // Власна сторінка входу замість стандартної сторінки Spring Security
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // ВІДДІЛЕННЯ
    @GetMapping("/departments")
    public String viewDepartments(Model model, Authentication authentication) {
        addUserInfo(model, authentication);
        model.addAttribute("departments", departmentService.getAllDepartments());

        return "index";
    }

    @PostMapping("/department/add")
    public String addDepartment(@ModelAttribute Department department) {
        departmentService.saveDepartment(department);
        return "redirect:/departments";
    }

    @GetMapping("/department/{id}/edit")
    public String editDepartmentForm(@PathVariable Long id, Model model, Authentication authentication) {
        addUserInfo(model, authentication);
        model.addAttribute("department", departmentService.getDepartmentById(id));
        return "department-edit";
    }

    @PostMapping("/department/{id}/edit")
    public String editDepartment(@PathVariable Long id, @ModelAttribute Department department) {
        departmentService.updateDepartment(id, department);
        return "redirect:/departments";
    }

    @PostMapping("/department/delete/{id}")
    public String deleteDepartment(@PathVariable Long id) {
        departmentService.deleteDepartment(id);
        return "redirect:/departments";
    }

    // ХВОРІ
    @GetMapping("/department/{id}/patients")
    public String viewPatients(@PathVariable Long id, Model model, Authentication authentication) {
        addUserInfo(model, authentication);
        model.addAttribute("department", departmentService.getDepartmentById(id));
        model.addAttribute("patients", patientService.getPatientsByDepartmentId(id));

        return "patients";
    }

    @PostMapping("/patient/add")
    public String addPatient(@ModelAttribute Patient patient, @RequestParam Long departmentId) {
        patientService.savePatient(patient, departmentId);
        return "redirect:/department/" + departmentId + "/patients";
    }

    @GetMapping("/patient/{id}/edit")
    public String editPatientForm(@PathVariable Long id, Model model, Authentication authentication) {
        addUserInfo(model, authentication);
        model.addAttribute("patient", patientService.getPatientById(id));
        model.addAttribute("departments", departmentService.getAllDepartments());
        return "patient-edit";
    }

    @PostMapping("/patient/{id}/edit")
    public String editPatient(@PathVariable Long id, @ModelAttribute Patient data, @RequestParam Long departmentId) {
        Patient patient = patientService.updatePatient(id, data, departmentId);
        return "redirect:/department/" + patient.getDepartment().getId() + "/patients";
    }

    @PostMapping("/patient/delete/{id}")
    public String deletePatient(@PathVariable Long id) {
        // Треба дізнатися ID відділення перед видаленням, щоб правильно повернутися назад
        Long departmentId = patientService.getPatientById(id).getDepartment().getId();
        patientService.deletePatient(id);

        return "redirect:/department/" + departmentId + "/patients";
    }

    // ПОКАЗНИКИ
    @GetMapping("/patient/{id}/indicators")
    public String viewIndicators(@PathVariable Long id, Model model, Authentication authentication) {
        addUserInfo(model, authentication);
        model.addAttribute("patient", patientService.getPatientById(id));
        model.addAttribute("indicators", indicatorService.getIndicatorsByPatientId(id));

        return "indicators";
    }

    @PostMapping("/indicator/add")
    public String addIndicator(@ModelAttribute Indicator indicator, @RequestParam Long patientId) {
        indicatorService.saveIndicator(indicator, patientId);
        return "redirect:/patient/" + patientId + "/indicators";
    }

    @GetMapping("/indicator/{id}/edit")
    public String editIndicatorForm(@PathVariable Long id, Model model, Authentication authentication) {
        addUserInfo(model, authentication);
        model.addAttribute("indicator", indicatorService.getIndicatorById(id));
        return "indicator-edit";
    }

    @PostMapping("/indicator/{id}/edit")
    public String editIndicator(@PathVariable Long id, @ModelAttribute Indicator data) {
        Indicator indicator = indicatorService.updateIndicator(id, data);
        return "redirect:/patient/" + indicator.getPatient().getId() + "/indicators";
    }

    @PostMapping("/indicator/delete/{id}")
    public String deleteIndicator(@PathVariable Long id) {
        Long patientId = indicatorService.getIndicatorById(id).getPatient().getId();
        indicatorService.deleteIndicator(id);

        return "redirect:/patient/" + patientId + "/indicators";
    }
}
