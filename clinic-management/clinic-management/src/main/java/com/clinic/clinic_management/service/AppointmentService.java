package com.clinic.clinic_management.service;

import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.springframework.stereotype.Service;

import com.clinic.clinic_management.entity.Appointment;
import com.clinic.clinic_management.entity.Doctor;
import com.clinic.clinic_management.repository.AppointmentRepository;
import com.clinic.clinic_management.exception.AppointmentConflictException;

@Service
public class AppointmentService {
    private final AppointmentRepository repo;
    private final DoctorService doctorService;

    public AppointmentService(AppointmentRepository repo, DoctorService doctorService) {
        this.repo = repo;
        this.doctorService = doctorService;
    }

    public Appointment save(Appointment appointment) {
        // Only validate overlapping appointments for new appointments (no ID)
        if (appointment.getId() == null) {
            // Validate overlapping appointments for patient
            List<Appointment> overlappingPatientAppointments = repo.findOverlappingAppointmentsForPatient(
                appointment.getPatient().getId(),
                appointment.getAppointmentDate(),
                appointment.getTimeSlot()
            );
            if (!overlappingPatientAppointments.isEmpty()) {
                throw new AppointmentConflictException("The patient already has an appointment at the selected time.");
            }

            // Validate overlapping appointments for doctor
            List<Appointment> overlappingDoctorAppointments = repo.findOverlappingAppointmentsForDoctor(
                appointment.getDoctor().getId(),
                appointment.getAppointmentDate(),
                appointment.getTimeSlot()
            );
            if (!overlappingDoctorAppointments.isEmpty()) {
                throw new AppointmentConflictException("The doctor already has an appointment at the selected time.");
            }
        }

        return repo.save(appointment);
    }

    public Appointment findById(Long id) {
        return repo.findById(id).orElse(null);
    }

    public List<Appointment> findAll() {
        return repo.findAll();
    }

    public List<Appointment> findByPatientId(Long patientId) {
        return repo.findByPatientId(patientId);
    }

    public List<Appointment> findByDoctorId(Long doctorId) {
        return repo.findByDoctorId(doctorId);
    }

    public List<Doctor> findAvailableDoctors(LocalDate date, LocalTime timeSlot) {
        // Get all doctors
        List<Doctor> allDoctors = doctorService.findAll();
        
        // Get appointments for the given date and time slot
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();
        List<Appointment> appointments = repo.findByTimeSlotAndAppointmentDateBetween(timeSlot.toString(), startOfDay, endOfDay);
        
        // Filter out doctors who have appointments at the given time slot
        return allDoctors.stream()
            .filter(doctor -> {
                long doctorAppointments = appointments.stream()
                    .filter(appt -> appt.getDoctor().getId().equals(doctor.getId()))
                    .count();
                return doctorAppointments == 0;
            })
            .collect(Collectors.toList());
    }
}
