package com.clinic.clinic_management.service;

import com.clinic.clinic_management.entity.Patient;
import com.clinic.clinic_management.repository.PatientJdbcRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PatientService {
    @Autowired
    private PatientJdbcRepository patientJdbcRepository;

    public int registerPatient(Patient patient) {
        return patientJdbcRepository.save(patient);
    }

    public Patient findByUsername(String username) {
        return patientJdbcRepository.findByUsername(username);
    }
}
