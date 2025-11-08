package com.clinic.clinic_management.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.clinic.clinic_management.entity.Doctor;
import com.clinic.clinic_management.entity.Patient;
import com.clinic.clinic_management.repository.DoctorRepository;
import com.clinic.clinic_management.repository.PatientRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Doctor doctor = doctorRepository.findByUsername(username);
        if (doctor != null) {
            return doctor;
        }
        
        Patient patient = patientRepository.findByUsername(username);
        if (patient != null) {
            return patient;
        }

        throw new UsernameNotFoundException("User not found with username: " + username);
    }
}