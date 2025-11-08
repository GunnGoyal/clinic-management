package com.clinic.clinic_management.model;

import java.time.LocalDate;

public class MedicalHistoryDto {
    private Long appointmentId;
    private LocalDate appointmentDate;
    private String doctorName;
    private String doctorSpecialization;
    private String medication;
    private String dosage;
    private String instructions;
    private LocalDate prescriptionDate;
    private String appointmentStatus;

    // Constructors
    public MedicalHistoryDto() {}

    public MedicalHistoryDto(Long appointmentId, LocalDate appointmentDate, String doctorName, 
                           String doctorSpecialization, String medication, String dosage, 
                           String instructions, LocalDate prescriptionDate, String appointmentStatus) {
        this.appointmentId = appointmentId;
        this.appointmentDate = appointmentDate;
        this.doctorName = doctorName;
        this.doctorSpecialization = doctorSpecialization;
        this.medication = medication;
        this.dosage = dosage;
        this.instructions = instructions;
        this.prescriptionDate = prescriptionDate;
        this.appointmentStatus = appointmentStatus;
    }

    // Getters and setters
    public Long getAppointmentId() { return appointmentId; }
    public void setAppointmentId(Long appointmentId) { this.appointmentId = appointmentId; }

    public LocalDate getAppointmentDate() { return appointmentDate; }
    public void setAppointmentDate(LocalDate appointmentDate) { this.appointmentDate = appointmentDate; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getDoctorSpecialization() { return doctorSpecialization; }
    public void setDoctorSpecialization(String doctorSpecialization) { this.doctorSpecialization = doctorSpecialization; }

    public String getMedication() { return medication; }
    public void setMedication(String medication) { this.medication = medication; }

    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }

    public LocalDate getPrescriptionDate() { return prescriptionDate; }
    public void setPrescriptionDate(LocalDate prescriptionDate) { this.prescriptionDate = prescriptionDate; }

    public String getAppointmentStatus() { return appointmentStatus; }
    public void setAppointmentStatus(String appointmentStatus) { this.appointmentStatus = appointmentStatus; }
}