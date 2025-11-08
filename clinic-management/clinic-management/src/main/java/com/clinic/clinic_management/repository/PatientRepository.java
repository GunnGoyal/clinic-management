package com.clinic.clinic_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.clinic.clinic_management.entity.Patient;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    Patient findByUsername(String username);
}
