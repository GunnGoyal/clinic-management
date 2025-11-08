package com.clinic.clinic_management.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.clinic.clinic_management.entity.Appointment;
import com.clinic.clinic_management.entity.Doctor;
import com.clinic.clinic_management.model.AppointmentDto;
import com.clinic.clinic_management.model.DoctorDto;
import com.clinic.clinic_management.model.MedicalHistoryDto;
import com.clinic.clinic_management.model.PatientDto;
import com.clinic.clinic_management.service.AppointmentService;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {
    private final AppointmentService service;
    private final com.clinic.clinic_management.service.PrescriptionService prescriptionService;
    private final com.clinic.clinic_management.service.BillService billService;

    public AppointmentController(AppointmentService service,
                                 com.clinic.clinic_management.service.PrescriptionService prescriptionService,
                                 com.clinic.clinic_management.service.BillService billService) {
        this.service = service;
        this.prescriptionService = prescriptionService;
        this.billService = billService;
    }
    // Doctor adds prescription and billing after patient met
    @PostMapping("/{id}/prescribe")
    public ResponseEntity<String> addPrescriptionAndBill(
            @PathVariable Long id,
            @RequestBody PrescriptionAndBillRequest req) {
        Appointment appt = service.findById(id);
        if (appt == null || !"MET".equals(appt.getStatus())) return ResponseEntity.badRequest().body("Appointment not met");

        com.clinic.clinic_management.entity.Prescription existingPrescription = prescriptionService.findByAppointmentId(id);
        if (existingPrescription != null) {
            System.out.println("409 Conflict: Found existing prescription for appointment " + id);
            return ResponseEntity.status(409).body("Prescription already exists for this appointment.");
        }

        // Create prescription
        com.clinic.clinic_management.entity.Prescription presc = new com.clinic.clinic_management.entity.Prescription();
        presc.setDoctor(appt.getDoctor());
        presc.setPatient(appt.getPatient());
        presc.setMedication(req.medication);
        presc.setDosage(req.dosage);
        presc.setInstructions(req.instructions);
        presc.setPrescriptionDate(java.time.LocalDate.now());
        presc.setAppointment(appt); // This was the missing line
        prescriptionService.save(presc);

        // Create bill
        com.clinic.clinic_management.entity.Bill bill = new com.clinic.clinic_management.entity.Bill();
        bill.setPatient(appt.getPatient());
        bill.setAppointment(appt);
        bill.setAmount(req.amount);
        bill.setBillingDate(java.time.LocalDate.now());
        bill.setStatus("UNPAID");
        bill.setPaid(false); // Set default value for 'paid' field
        billService.save(bill);

        appt.setStatus("PRESCRIBED");
        service.save(appt);
        return ResponseEntity.ok("Prescription and bill added");
    }

    public static class PrescriptionAndBillRequest {
        public String medication;
        public String dosage;
        public String instructions;
        public java.math.BigDecimal amount;
    }

    @PostMapping
        public ResponseEntity<?> bookAppointment(@RequestBody Appointment appointment, org.springframework.security.core.Authentication authentication) {
            // Log the authenticated user and patient info
            String username = authentication != null ? authentication.getName() : "anonymous";
            String patientUsername = appointment.getPatient() != null ? appointment.getPatient().getUsername() : null;
            System.out.println("Book appointment requested by: " + username);
            System.out.println("Patient username in request: " + patientUsername);

            // Validate patientId matches authenticated user
            if (patientUsername == null) {
                System.out.println("Missing patient information in request.");
                return ResponseEntity.status(400).body("Missing patient information in request.");
            }
            if (!patientUsername.equals(username)) {
                String msg = "You are not authorized to book an appointment for another patient. Authenticated: " + username + ", Request: " + patientUsername;
                System.out.println(msg);
                return ResponseEntity.status(403).body(msg);
            }

            Appointment saved = service.save(appointment);
            return ResponseEntity.ok(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Appointment> getAppointment(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<Appointment>> getAllAppointments() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<AppointmentDto>> getAppointmentsByPatient(@PathVariable Long patientId) {
        List<Appointment> appointments = service.findByPatientId(patientId);
        List<AppointmentDto> dtos = appointments.stream().map(this::convertToDto).collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<AppointmentDto>> getAppointmentsByDoctor(@PathVariable Long doctorId) {
        List<Appointment> appointments = service.findByDoctorId(doctorId);
        List<AppointmentDto> dtos = appointments.stream().map(this::convertToDto).collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    // Doctor accepts appointment
    @PostMapping("/{id}/accept")
    public ResponseEntity<Appointment> acceptAppointment(@PathVariable Long id) {
        Appointment appt = service.findById(id);
        if (appt == null) return ResponseEntity.notFound().build();
        appt.setStatus("ACCEPTED");
        return ResponseEntity.ok(service.save(appt));
    }

    // Doctor rejects appointment
    @PostMapping("/{id}/reject")
    public ResponseEntity<AppointmentDto> rejectAppointment(@PathVariable Long id) {
        Appointment appt = service.findById(id);
        if (appt == null) {
            return ResponseEntity.notFound().build();
        }
        appt.setStatus("REJECTED");
        Appointment updatedAppt = service.save(appt);
        return ResponseEntity.ok(convertToDto(updatedAppt));
    }

    // Patient marks appointment as met
    @PostMapping("/{id}/met")
    public ResponseEntity<AppointmentDto> markAsMet(@PathVariable Long id) {
        Appointment appt = service.findById(id);
        if (appt == null) {
            return ResponseEntity.notFound().build();
        }
        appt.setStatus("MET");
        Appointment updatedAppt = service.save(appt);
        return ResponseEntity.ok(convertToDto(updatedAppt));
    }

    private AppointmentDto convertToDto(Appointment appointment) {
        AppointmentDto dto = new AppointmentDto();
        dto.setId(appointment.getId());
        dto.setAppointmentDate(appointment.getAppointmentDate());
        dto.setTimeSlot(appointment.getTimeSlot());
        dto.setStatus(appointment.getStatus());

        if (appointment.getPatient() != null) {
            PatientDto patientDto = new PatientDto();
            patientDto.setId(appointment.getPatient().getId());
            patientDto.setName(appointment.getPatient().getName());
            patientDto.setUsername(appointment.getPatient().getUsername());
            dto.setPatient(patientDto);
        }

        if (appointment.getDoctor() != null) {
            DoctorDto doctorDto = new DoctorDto();
            doctorDto.setId(appointment.getDoctor().getId());
            doctorDto.setName(appointment.getDoctor().getName());
            doctorDto.setSpecialization(appointment.getDoctor().getSpecialization());
            dto.setDoctor(doctorDto);
        }

        return dto;
    }

    @GetMapping("/available-doctors")
    public ResponseEntity<?> getAvailableDoctors(
            @RequestParam String date,
            @RequestParam String timeSlot) {
        try {
            LocalDate appointmentDate = LocalDate.parse(date);
            LocalTime appointmentTime;
            try {
                appointmentTime = LocalTime.parse(timeSlot);
            } catch (Exception e) {
                // Try parsing with added ":00" for seconds if not provided
                appointmentTime = LocalTime.parse(timeSlot + ":00");
            }
            List<Doctor> availableDoctors = service.findAvailableDoctors(appointmentDate, appointmentTime);
            return ResponseEntity.ok(availableDoctors);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body("Error: " + e.getMessage() + ". Expected format: date='2025-09-18', timeSlot='09:00'");
        }
    }

    // Get patient's medical history
    @GetMapping("/patient/{patientId}/medical-history")
    public ResponseEntity<List<MedicalHistoryDto>> getPatientMedicalHistory(@PathVariable Long patientId) {
        try {
            List<MedicalHistoryDto> medicalHistory = prescriptionService.getPatientMedicalHistory(patientId);
            return ResponseEntity.ok(medicalHistory);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

}
