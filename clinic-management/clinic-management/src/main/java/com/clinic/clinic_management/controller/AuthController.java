package com.clinic.clinic_management.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.clinic.clinic_management.config.JwtTokenProvider;
import com.clinic.clinic_management.entity.Doctor;
import com.clinic.clinic_management.entity.Patient;
import com.clinic.clinic_management.model.LoginRequest;
import com.clinic.clinic_management.model.SignUpRequest;
import com.clinic.clinic_management.repository.DoctorRepository;
import com.clinic.clinic_management.repository.PatientRepository;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String jwt = tokenProvider.generateToken(authentication);
        return ResponseEntity.ok(jwt);
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody SignUpRequest signUpRequest) {
        if (doctorRepository.findByUsername(signUpRequest.getUsername()) != null || patientRepository.findByUsername(signUpRequest.getUsername()) != null) {
            return ResponseEntity.badRequest().body("Username is already taken!");
        }

        if ("doctor".equalsIgnoreCase(signUpRequest.getRole())) {
            Doctor doctor = new Doctor();
            doctor.setUsername(signUpRequest.getUsername());
            doctor.setPassword(passwordEncoder.encode(signUpRequest.getPassword()));
            doctor.setName(signUpRequest.getName());
            doctor.setSpecialization(signUpRequest.getSpecialization());
            doctorRepository.save(doctor);
        } else {
            Patient patient = new Patient();
            patient.setUsername(signUpRequest.getUsername());
            patient.setPassword(passwordEncoder.encode(signUpRequest.getPassword()));
            patientRepository.save(patient);
        }

        return ResponseEntity.ok("User registered successfully");
    }
}