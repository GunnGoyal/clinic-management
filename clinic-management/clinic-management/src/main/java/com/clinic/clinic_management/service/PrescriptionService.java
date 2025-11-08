package com.clinic.clinic_management.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.clinic.clinic_management.entity.Prescription;
import com.clinic.clinic_management.model.MedicalHistoryDto;
import com.clinic.clinic_management.repository.PrescriptionRepository;

@Service
public class PrescriptionService {

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    public List<Prescription> findAll() {
        return prescriptionRepository.findAll();
    }

    public Prescription findById(Long id) {
        return prescriptionRepository.findById(id).orElse(null);
    }

    public Prescription save(Prescription prescription) {
        return prescriptionRepository.save(prescription);
    }

    public List<Prescription> findByPatientId(Long patientId) {
        return prescriptionRepository.findByPatientId(patientId);
    }

    public List<Prescription> findByDoctorId(Long doctorId) {
        return prescriptionRepository.findByDoctorId(doctorId);
    }

    public Prescription findByAppointmentId(Long appointmentId) {
        return prescriptionRepository.findByAppointment_Id(appointmentId);
    }

    public List<MedicalHistoryDto> getPatientMedicalHistory(Long patientId) {
        System.out.println("Getting medical history for patient ID: " + patientId);
        List<Prescription> prescriptions = prescriptionRepository.findPatientMedicalHistory(patientId);
        System.out.println("Found " + prescriptions.size() + " prescriptions for patient " + patientId);
        
        return prescriptions.stream()
            .map(prescription -> {
                System.out.println("Processing prescription: " + prescription.getMedication() + " by Dr. " + prescription.getDoctor().getName());
                return new MedicalHistoryDto(
                    prescription.getAppointment().getId(),
                    prescription.getAppointment().getAppointmentDate().toLocalDate(),
                    prescription.getDoctor().getName(),
                    prescription.getDoctor().getSpecialization(),
                    prescription.getMedication(),
                    prescription.getDosage(),
                    prescription.getInstructions(),
                    prescription.getPrescriptionDate(),
                    prescription.getAppointment().getStatus()
                );
            })
            .collect(Collectors.toList());
    }
}