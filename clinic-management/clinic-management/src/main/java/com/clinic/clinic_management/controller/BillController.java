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

import com.clinic.clinic_management.entity.Appointment;
import com.clinic.clinic_management.entity.Bill;
import com.clinic.clinic_management.model.AppointmentDto;
import com.clinic.clinic_management.model.BillDto;
import com.clinic.clinic_management.model.DoctorDto;
import com.clinic.clinic_management.model.PatientDto;
import com.clinic.clinic_management.service.BillService;

@RestController
@RequestMapping("/api/bills")
public class BillController {

    @Autowired
    private BillService billService;

    @GetMapping
    public List<BillDto> getAllBills() {
        return billService.findAll().stream().map(this::convertToDto).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BillDto> getBillById(@PathVariable Long id) {
        Bill bill = billService.findById(id);
        if (bill == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertToDto(bill));
    }


    @PostMapping
    public Bill createBill(@RequestBody Bill bill) {
        return billService.save(bill);
    }

    // Mark bill as paid
    @PostMapping("/{id}/pay")
    public ResponseEntity<BillDto> payBill(@PathVariable Long id) {
        Bill bill = billService.findById(id);
        if (bill != null) {
            bill.setStatus("PAID");
            Bill savedBill = billService.save(bill);
            return ResponseEntity.ok(convertToDto(savedBill));
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/patient/{patientId}")
    public List<BillDto> getBillsByPatient(@PathVariable Long patientId) {
        return billService.findByPatientId(patientId).stream().map(this::convertToDto).collect(Collectors.toList());
    }

    private BillDto convertToDto(Bill bill) {
        BillDto billDto = new BillDto();
        billDto.setId(bill.getId());
        billDto.setAmount(bill.getAmount());
        billDto.setBillingDate(bill.getBillingDate());
        billDto.setPaid("PAID".equalsIgnoreCase(bill.getStatus()));

        if (bill.getAppointment() != null) {
            billDto.setAppointment(convertToDto(bill.getAppointment()));
        }

        return billDto;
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
}