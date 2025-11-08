package com.clinic.clinic_management.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinic.clinic_management.entity.Prescription;
import com.clinic.clinic_management.model.DoctorDto;
import com.clinic.clinic_management.model.PatientDto;
import com.clinic.clinic_management.model.PrescriptionDto;
import com.clinic.clinic_management.service.BillService;
import com.clinic.clinic_management.service.PrescriptionService;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    @Autowired
    private PrescriptionService prescriptionService;

    @Autowired
    private BillService billService;

    @GetMapping
    public List<PrescriptionDto> getAllPrescriptions() {
        return prescriptionService.findAll().stream().map(this::convertToDto).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PrescriptionDto> getPrescriptionById(@PathVariable Long id) {
        Prescription prescription = prescriptionService.findById(id);
        if (prescription == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertToDto(prescription));
    }

    @PostMapping
    public Prescription createPrescription(@RequestBody Prescription prescription) {
        return prescriptionService.save(prescription);
    }

    @GetMapping("/patient/{patientId}")
    public List<PrescriptionDto> getPrescriptionsByPatient(@PathVariable Long patientId) {
        return prescriptionService.findByPatientId(patientId).stream().map(this::convertToDto).collect(Collectors.toList());
    }

    @GetMapping("/doctor/{doctorId}")
    public List<PrescriptionDto> getPrescriptionsByDoctor(@PathVariable Long doctorId) {
        return prescriptionService.findByDoctorId(doctorId).stream().map(this::convertToDto).collect(Collectors.toList());
    }

    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<PrescriptionDto> getPrescriptionForAppointment(@PathVariable Long appointmentId) {
        com.clinic.clinic_management.entity.Bill bill = billService.findByAppointmentId(appointmentId);

        if (bill == null) {
            return ResponseEntity.notFound().build();
        }

        if (!"PAID".equalsIgnoreCase(bill.getStatus())) {
            return ResponseEntity.status(403).body(null);
        }

        Prescription prescription = prescriptionService.findByAppointmentId(appointmentId);
        if (prescription == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertToDto(prescription));
    }

    private PrescriptionDto convertToDto(Prescription prescription) {
        PrescriptionDto dto = new PrescriptionDto();
        dto.setId(prescription.getId());
        dto.setMedication(prescription.getMedication());
        dto.setDosage(prescription.getDosage());
        dto.setInstructions(prescription.getInstructions());
        dto.setPrescriptionDate(prescription.getPrescriptionDate());

        if (prescription.getPatient() != null) {
            PatientDto patientDto = new PatientDto();
            patientDto.setId(prescription.getPatient().getId());
            patientDto.setName(prescription.getPatient().getName());
            patientDto.setUsername(prescription.getPatient().getUsername());
            dto.setPatient(patientDto);
        }

        if (prescription.getDoctor() != null) {
            DoctorDto doctorDto = new DoctorDto();
            doctorDto.setId(prescription.getDoctor().getId());
            doctorDto.setName(prescription.getDoctor().getName());
            doctorDto.setSpecialization(prescription.getDoctor().getSpecialization());
            dto.setDoctor(doctorDto);
        }

        return dto;
    }
}