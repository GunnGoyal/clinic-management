package com.clinic.clinic_management.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinic.clinic_management.entity.Doctor;
import com.clinic.clinic_management.service.DoctorService;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    @Autowired
    private DoctorService doctorService;

    @GetMapping
    public List<Doctor> getAllDoctors() {
        return doctorService.findAll();
    }

    @GetMapping("/username/{username}")
    public Doctor getDoctorByUsername(@org.springframework.web.bind.annotation.PathVariable String username) {
        return doctorService.findByUsername(username);
    }

    @DeleteMapping("/purge-deleted")
    public void purgeDeletedDoctors() {
        doctorService.purgeDeletedDoctors();
    }
}
