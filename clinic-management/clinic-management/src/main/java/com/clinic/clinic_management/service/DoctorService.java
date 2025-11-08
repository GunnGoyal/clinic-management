package com.clinic.clinic_management.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.clinic.clinic_management.entity.Doctor;
import com.clinic.clinic_management.repository.DoctorRepository;

@Service
public class DoctorService {

    @Autowired
    private DoctorRepository doctorRepository;

    public List<Doctor> findAll() {
        return doctorRepository.findAll();
    }

    public Doctor findByUsername(String username) {
        return doctorRepository.findByUsername(username);
    }

    public void purgeDeletedDoctors() {
        List<Doctor> deletedDoctors = doctorRepository.findByDeletedTrue();
        doctorRepository.deleteAll(deletedDoctors);
    }
}
