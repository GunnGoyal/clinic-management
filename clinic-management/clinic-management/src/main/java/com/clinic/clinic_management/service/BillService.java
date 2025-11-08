package com.clinic.clinic_management.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.clinic.clinic_management.entity.Bill;
import com.clinic.clinic_management.repository.BillRepository;

@Service
public class BillService {

    @Autowired
    private BillRepository billRepository;

    public List<Bill> findAll() {
        return billRepository.findAll();
    }

    public Bill findById(Long id) {
        return billRepository.findById(id).orElse(null);
    }

    public Bill save(Bill bill) {
        return billRepository.save(bill);
    }

    public List<Bill> findByPatientId(Long patientId) {
        return billRepository.findByPatientId(patientId);
    }

    public Bill findByAppointmentId(Long appointmentId) {
        return billRepository.findByAppointment_Id(appointmentId);
    }
}