package com.clinic.clinic_management.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.clinic.clinic_management.entity.Appointment;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatientId(Long patientId);
    List<Appointment> findByDoctorId(Long doctorId);
    List<Appointment> findByTimeSlotAndAppointmentDateBetween(String timeSlot, LocalDateTime startDate, LocalDateTime endDate);

    @Query("SELECT a FROM Appointment a WHERE a.patient.id = :patientId AND a.appointmentDate = :appointmentDate AND a.timeSlot = :timeSlot")
    List<Appointment> findOverlappingAppointmentsForPatient(@Param("patientId") Long patientId, @Param("appointmentDate") LocalDateTime appointmentDate, @Param("timeSlot") String timeSlot);

    @Query("SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId AND a.appointmentDate = :appointmentDate AND a.timeSlot = :timeSlot")
    List<Appointment> findOverlappingAppointmentsForDoctor(@Param("doctorId") Long doctorId, @Param("appointmentDate") LocalDateTime appointmentDate, @Param("timeSlot") String timeSlot);
}
