package com.clinic.clinic_management.controller;

import com.clinic.clinic_management.entity.Patient;
import com.clinic.clinic_management.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/patients")
public class PatientController {
    @Autowired
    private PatientService patientService;

    @PostMapping("/register")
    public ResponseEntity<String> registerPatient(@RequestBody Patient patient) {
        int result = patientService.registerPatient(patient);
        if (result > 0) {
            return ResponseEntity.ok("Patient registered successfully");
        } else {
            return ResponseEntity.badRequest().body("Registration failed");
        }
    }
    @GetMapping("/username/{username}")
    public Patient getPatientByUsername(@PathVariable String username) {
        return patientService.findByUsername(username);
    }
}
