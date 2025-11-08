package com.clinic.clinic_management.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.clinic.clinic_management.entity.Prescription;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    List<Prescription> findByPatientId(Long patientId);
    List<Prescription> findByDoctorId(Long doctorId);
    Prescription findByAppointment_Id(Long appointmentId);
    
    @Query("SELECT p FROM Prescription p " +
           "WHERE p.patient.id = :patientId " +
           "ORDER BY p.prescriptionDate DESC")
    List<Prescription> findPatientMedicalHistory(@Param("patientId") Long patientId);
}
